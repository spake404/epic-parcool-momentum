#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D MaskSampler;
uniform vec2 center;
uniform float intensity;
uniform float strength;
uniform float blurStart;
uniform float blurFull;
uniform float fastRunIntensity;
uniform float fastRunBlurStrength;
uniform float fastRunEdgeStart;
uniform float fastRunEdgeFull;
uniform float fastRunWarpAmount;
uniform float fastRunRadialStretch;
uniform float fastRunSpeedLineIntensity;
uniform float fastRunSpeedLineDensity;
uniform float fastRunSpeedLineLength;
uniform float fastRunSpeedLineCenterClearRadius;
uniform float fastRunSpeedLineOuterFadeStart;
uniform float fastRunSpeedLineTravel;
uniform float warpPulse;
uniform float warpStrength;
uniform float warpStart;
uniform float warpFull;
uniform float chromaticStrength;
uniform int samples;
uniform float maskEnabled;
uniform float filterStrength;
uniform vec3 filterColor;
uniform float filterDarkness;
uniform float filterDebug;
uniform vec2 OutSize;

in vec2 texCoord;
out vec4 fragColor;

float epmHash(float value) {
    value = fract(value * 0.1031);
    value *= value + 33.33;
    value *= value + value;
    return fract(value);
}

float epmSpeedLineLayer(
        float angularPosition,
        float radialPosition,
        float travel,
        float sectorCount,
        float seed,
        float density,
        float lineLength,
        float travelScale,
        float widthScale) {
    float sectorCoordinate = angularPosition * sectorCount;
    float sectorIndex = floor(sectorCoordinate);
    float lineCenter = mix(0.15, 0.85, epmHash(sectorIndex + seed + 7.13));
    float angularDistance = abs(fract(sectorCoordinate) - lineCenter);
    float lineEnabled = 1.0 - step(density, epmHash(sectorIndex + seed));
    float lineWidth = mix(0.025, 0.115, epmHash(sectorIndex + seed + 19.37)) * widthScale;
    float angularSoftness = max(fwidth(sectorCoordinate) * 1.5, 0.0025);
    float angularMask = 1.0 - smoothstep(lineWidth, lineWidth + angularSoftness, angularDistance);

    float randomizedLength = clamp(
        lineLength * mix(0.55, 1.25, epmHash(sectorIndex + seed + 31.91)),
        0.02,
        0.90
    );
    float radialPhase = fract(
        radialPosition - travel * travelScale - epmHash(sectorIndex + seed + 53.47)
    );
    float radialSoftness = max(fwidth(radialPosition) * 2.0, 0.0025);
    float radialMask = smoothstep(0.0, radialSoftness, radialPhase)
        * (1.0 - smoothstep(
            max(0.0, randomizedLength - radialSoftness),
            randomizedLength,
            radialPhase
        ));
    float outwardBrightness = mix(
        0.35,
        1.0,
        smoothstep(0.0, randomizedLength, radialPhase)
    );
    float brightness = mix(0.45, 1.0, epmHash(sectorIndex + seed + 71.29));
    return lineEnabled * angularMask * radialMask * outwardBrightness * brightness;
}

void main() {
    vec2 direction = texCoord - center;
    float distanceFromCenter = length(direction);
    vec2 normalizedDirection = vec2(0.0);
    if (distanceFromCenter > 0.00001) {
        normalizedDirection = direction / distanceFromCenter;
    }

    vec2 rectangularDistance = abs(direction) * 2.0;
    float edgePosition = max(rectangularDistance.x, rectangularDistance.y);
	float edgeMask = smoothstep(blurStart, blurFull, edgePosition);
	float fastRunEdgeMask = smoothstep(fastRunEdgeStart, fastRunEdgeFull, edgePosition);
	float warpMask = smoothstep(warpStart, warpFull, edgePosition);
	float fastRunRadialMask = edgePosition * edgePosition;
	float warpAmount = clamp(
		warpStrength * warpPulse * warpMask
			+ fastRunWarpAmount * fastRunEdgeMask
			+ fastRunRadialStretch * fastRunRadialMask,
		0.0,
		0.95
	);
    vec2 warpedUv = clamp(center + direction * (1.0 - warpAmount), vec2(0.001), vec2(0.999));
    vec2 offset = normalizedDirection * (
        strength * intensity * edgeMask
        + fastRunBlurStrength * fastRunIntensity * fastRunEdgeMask
    );

    vec4 color = texture(DiffuseSampler, warpedUv);
    if (dot(offset, offset) > 0.0) {
        float totalWeight = 1.0;
        for (int sampleIndex = 1; sampleIndex < samples; sampleIndex++) {
            float progress = float(sampleIndex) / float(samples);
            float weight = pow(1.0 - progress, 2.0);
            vec2 sampleUv = clamp(warpedUv - offset * progress, vec2(0.001), vec2(0.999));
            color += texture(DiffuseSampler, sampleUv) * weight;
            totalWeight += weight;
        }
        color /= totalWeight;
    }

    float chromaticMask = warpPulse * warpMask;
    if (chromaticStrength > 0.000001 && chromaticMask > 0.000001) {
        vec2 chromaticOffset = normalizedDirection * chromaticStrength * chromaticMask;
        color.r = texture(DiffuseSampler, clamp(warpedUv + chromaticOffset, vec2(0.001), vec2(0.999))).r;
        color.b = texture(DiffuseSampler, clamp(warpedUv - chromaticOffset, vec2(0.001), vec2(0.999))).b;
    }

    float protectedPixel = 0.0;
    if (maskEnabled > 0.5) {
        protectedPixel = smoothstep(0.02, 0.20, texture(MaskSampler, texCoord).a);
    }
    float filterAmount = filterStrength * (1.0 - protectedPixel);
    if (filterDebug > 0.5) {
        color.rgb = mix(color.rgb, filterColor, filterAmount);
    } else {
        color.rgb *= mix(vec3(1.0), filterColor, filterAmount);
        color.rgb *= 1.0 - filterDarkness * filterAmount;
    }

    if (fastRunSpeedLineIntensity > 0.000001) {
        float aspectRatio = OutSize.x / max(OutSize.y, 1.0);
        vec2 aspectDirection = vec2(direction.x * aspectRatio, direction.y);
        float circularRadius = length(aspectDirection) * 2.0;
        float angularPosition = atan(aspectDirection.y, aspectDirection.x) / 6.28318530718 + 0.5;
        float density = clamp(fastRunSpeedLineDensity, 0.0, 1.0);
        float lineLength = clamp(fastRunSpeedLineLength, 0.02, 0.90);
        float speedLines = 0.0;
        speedLines += epmSpeedLineLayer(
            angularPosition,
            edgePosition,
            fastRunSpeedLineTravel,
            48.0,
            11.0,
            density * 0.48,
            lineLength * 1.35,
            0.52,
            1.20
        );
        speedLines += epmSpeedLineLayer(
            angularPosition,
            edgePosition,
            fastRunSpeedLineTravel,
            76.0,
            47.0,
            density * 0.70,
            lineLength * 0.95,
            0.76,
            0.85
        ) * 0.70;
        speedLines += epmSpeedLineLayer(
            angularPosition,
            edgePosition,
            fastRunSpeedLineTravel,
            112.0,
            83.0,
            density * 0.95,
            lineLength * 0.60,
            1.00,
            0.55
        ) * 0.40;

        float centerClearRadius = clamp(fastRunSpeedLineCenterClearRadius, 0.0, 0.95);
        float centerMask = smoothstep(
            centerClearRadius,
            min(1.0, centerClearRadius + 0.12),
            circularRadius
        );
        float outerFadeStart = clamp(fastRunSpeedLineOuterFadeStart, 0.5, 0.999);
        float outerMask = 1.0 - smoothstep(outerFadeStart, 1.0, edgePosition);
        float speedLineAlpha = clamp(
            speedLines * fastRunSpeedLineIntensity * centerMask * outerMask,
            0.0,
            0.95
        );
        color.rgb = mix(color.rgb, vec3(1.0), speedLineAlpha);
    }
    fragColor = color;
}
