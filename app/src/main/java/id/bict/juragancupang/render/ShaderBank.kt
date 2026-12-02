package id.bict.juragancupang.render

import android.opengl.GLES30
import android.util.Log

object ShaderBank {
    private const val TAG = "ShaderBank"

    const val FISH_25D_VERT = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec2 aUv;
layout(location = 2) in vec3 aNormal;
layout(location = 3) in float aDepth;

uniform mat4 uMVP;
uniform mat4 uModel;
uniform mat3 uNormalMat;
uniform float uCycle;
uniform float uAmp;
uniform float uRuffle;
uniform float uFinSpread;
uniform float uBuccalSwell;
uniform float uTailBeat;
uniform float uFlare;
uniform float uGillFlare;
uniform float uFlipX;
uniform float uTurnCurl;
uniform float uPitchLag;
uniform float uScullPhase;

out vec2 vUv;
out vec3 vNorm;
out vec3 vBasisX;
out vec3 vBasisY;
out vec3 vWorldPos;
out float vDepth;
out float vWaveSlope;
out float vGillMask;

void main() {
    vUv = aUv;
    vDepth = aDepth;
    vec3 p = aPosition;

    float spineT = clamp((0.46 - p.x) / 1.08, 0.0, 1.0);
    float tailT = clamp((0.34 - p.x) / 0.96, 0.0, 1.0);
    float bodyCore = smoothstep(0.18, 0.50, aDepth);
    float finSoftness = 1.0 - bodyCore;

    // 1. Buccal pouch swell (Wild Mouthbrooder)
    float jawDx = (aUv.x - 0.75) / 0.11;
    float jawDy = (aUv.y - 0.40) / 0.085;
    float jawMask = max(0.0, 1.0 - (jawDx * jawDx + jawDy * jawDy));
    p.y -= jawMask * uBuccalSwell * 0.056;
    p.z += jawMask * uBuccalSwell * 0.036;

    // 2. Gill operculum & chin flare
    float gillDx = (aUv.x - 0.76) / 0.062;
    float gillDy = (aUv.y - 0.44) / 0.098;
    float gillPlate = max(0.0, 1.0 - (gillDx * gillDx + gillDy * gillDy)) * smoothstep(0.12, 0.40, aDepth);
    float jawDropDx = (aUv.x - 0.77) / 0.085;
    float jawDropDy = (aUv.y - 0.36) / 0.075;
    float jawDropMask = max(0.0, 1.0 - (jawDropDx * jawDropDx + jawDropDy * jawDropDy));
    float gillPulse = 0.80 + 0.20 * sin(uCycle * 2.2);
    p.z += gillPlate * uGillFlare * 0.085 * gillPulse;
    p.x -= gillPlate * uGillFlare * 0.022 * gillPulse;
    p.y -= jawDropMask * uGillFlare * 0.034 * gillPulse;
    vGillMask = clamp((gillPlate * 0.85 + jawDropMask * 0.65) * uGillFlare * (0.85 + 0.15 * gillPulse), 0.0, 1.0);

    // 3. Fin masks
    float tailZone = smoothstep(0.43, 0.24, aUv.x);
    float dorsalZone = smoothstep(0.54, 0.68, aUv.y) * smoothstep(0.72, 0.56, aUv.x) * (1.0 - tailZone);
    float analZone = smoothstep(0.46, 0.30, aUv.y) * smoothstep(0.78, 0.62, aUv.x) * (1.0 - tailZone);

    float spreadDelta = uFinSpread - 1.0;
    vec2 tailVec = vec2(aUv.x - 0.36, aUv.y - 0.49);
    p.xy += tailVec * spreadDelta * 0.30 * tailZone * finSoftness;
    p.y += dorsalZone * finSoftness * spreadDelta * 0.24;
    p.y -= analZone * finSoftness * spreadDelta * 0.26;

    // 4. 60fps S-wave swim
    float freq = 5.6 + uTailBeat * 2.8;
    float phase = tailT * freq - uCycle;
    float waveAmp = uAmp * 1.85 + uFlare * 0.022;
    float safeTail = max(0.0001, tailT);
    float spineCurve = smoothstep(0.0, 0.16, tailT) * pow(safeTail, 1.12);
    float thrustS = sin(phase) * waveAmp * spineCurve
                  + sin(phase * 1.9) * uTailBeat * 0.036 * pow(safeTail, 1.50);
    float headRecoil = -sin(-uCycle) * waveAmp * 0.12 * smoothstep(0.22, 0.55, aUv.x);

    // 5. Silk fin ripples & pectoral scull (secondary trailing edge feathering for liquid hover feel)
    float radialDist = length(vec2(0.36 - aUv.x, aUv.y - 0.49));
    float rayTheta = atan(aUv.y - 0.49, max(0.02, 0.36 - aUv.x));
    float caudalRipple = (sin(radialDist * 14.5 - uCycle * 1.48 + sin(rayTheta * 3.0) * 1.2)
                       + 0.42 * sin(radialDist * 8.5 - uCycle * 1.05 + rayTheta * 2.0))
                       * (0.024 + uRuffle * 0.036) * tailZone * finSoftness;
    float dorsalRipple = sin((0.68 - aUv.x) * 13.5 + (aUv.y - 0.54) * 8.5 - uCycle * 1.32)
                       * (0.020 + uRuffle * 0.030) * dorsalZone * finSoftness;
    float analRipple = sin((0.72 - aUv.x) * 12.5 + (0.45 - aUv.y) * 8.5 - uCycle * 1.32 + 1.1)
                     * (0.020 + uRuffle * 0.030) * analZone * finSoftness;

    float pecDx = (aUv.x - 0.65) / 0.11;
    float pecDy = (aUv.y - 0.42) / 0.11;
    float pecZone = max(0.0, 1.0 - (pecDx * pecDx + pecDy * pecDy))
                  * smoothstep(0.08, 0.28, aDepth) * (1.0 - smoothstep(0.74, 0.96, aDepth));
    float pecScull = sin(uScullPhase + (0.72 - aUv.x) * 9.5) * 0.034 * pecZone;

    p.y -= uPitchLag * (0.18 * pow(safeTail, 1.25) + 0.08 * finSoftness * tailT);
    p.y += thrustS * 0.48 + headRecoil * 0.35 + caudalRipple * 0.62 + dorsalRipple * 0.68 - analRipple * 0.68 + pecScull * 0.72;
    p.x -= (abs(caudalRipple) * 0.22 * tailZone + abs(dorsalRipple) * 0.20 * dorsalZone + abs(analRipple) * 0.20 * analZone + abs(pecScull) * 0.65 * pecZone);

    // 6. C-1 Continuous turnaround with volumetric girth preservation through 90 deg cross
    float flipSign = uFlipX >= 0.0 ? 1.0 : -1.0;
    float turnSin = sqrt(max(0.0, 1.0 - clamp(uFlipX * uFlipX, 0.0, 1.0)));
    float headPull = smoothstep(0.14, 0.56, aPosition.x);
    float tailWhip = pow(safeTail, 1.22) * (1.0 + 0.28 * finSoftness);

    p.x = p.x * uFlipX + uTurnCurl * turnSin * (0.20 * tailWhip - 0.15 * headPull);
    p.y += sin(spineT * 3.14159) * turnSin * 0.032;

    float zSideSign = aPosition.z >= 0.0 ? 1.0 : -1.0;
    p.z += zSideSign * bodyCore * 0.14 * turnSin;
    p.z += thrustS * 1.15 + caudalRipple + dorsalRipple + analRipple + pecScull;
    p.z += (headPull * 0.16 - tailWhip * 0.22) * turnSin
         + uTurnCurl * (1.0 - turnSin) * (0.04 * headPull - 0.10 * tailWhip);

    float dThrustDx = cos(phase) * waveAmp * (-freq / 0.96) * max(0.015, spineCurve);
    vWaveSlope = cos(phase) * waveAmp * 7.5;
    vec3 bentN = normalize(vec3((aNormal.x - dThrustDx * aNormal.z) * flipSign, aNormal.y, max(0.28, aNormal.z)));

    vec4 wp = uModel * vec4(p, 1.0);
    vWorldPos = wp.xyz;
    vNorm = normalize(uNormalMat * bentN);
    vBasisX = normalize(uNormalMat * vec3(flipSign, 0.0, 0.0));
    vBasisY = normalize(uNormalMat * vec3(0.0, 1.0, 0.0));
    gl_Position = uMVP * vec4(p, 1.0);
}
"""

    const val FISH_25D_FRAG = """#version 300 es
precision highp float;

uniform sampler2D uMap;
uniform sampler2D uDepthMap;
uniform vec3 uCameraPos;
uniform float uHasDepth;
uniform float uFlipX;
uniform float uDepthTint;
uniform float uTime;
uniform float uIrid;
uniform float uFlare;
uniform float uKetapang;
uniform float uMutantPrism;
uniform float uStressPallor;
uniform float uColorRichness;
uniform float uDisease;
uniform float uRarityAura;
uniform float uSelected;
uniform float uMythicElement;

in vec2 vUv;
in vec3 vNorm;
in vec3 vBasisX;
in vec3 vBasisY;
in vec3 vWorldPos;
in float vDepth;
in float vWaveSlope;
in float vGillMask;

out vec4 fragColor;

void main() {
    vec4 tex = texture(uMap, vUv);
    if (tex.a < 0.24) discard;
    float edgeTone = smoothstep(0.24, 0.58, tex.a);
    // Un-premultiply Android Bitmap RGB on interior fin rays while preventing low-alpha edge blowout
    vec3 unpremul = clamp(tex.rgb / max(tex.a, 0.04), 0.0, 1.0);
    vec3 baseRgb = mix(tex.rgb, unpremul, edgeTone);

    vec3 N = normalize(vNorm);
    if (uHasDepth > 0.5) {
        vec2 e = vec2(1.0 / 256.0, 1.0 / 192.0);
        float dL = texture(uDepthMap, clamp(vUv - vec2(e.x, 0.0), 0.0, 1.0)).r;
        float dR = texture(uDepthMap, clamp(vUv + vec2(e.x, 0.0), 0.0, 1.0)).r;
        float dD = texture(uDepthMap, clamp(vUv - vec2(0.0, e.y), 0.0, 1.0)).r;
        float dU = texture(uDepthMap, clamp(vUv + vec2(0.0, e.y), 0.0, 1.0)).r;
        N = normalize(N + vBasisX * ((dL - dR) * 0.95) + vBasisY * ((dD - dU) * 0.95));
    }

    vec3 V = normalize(uCameraPos - vWorldPos);
    vec3 L = normalize(vec3(0.32, 0.88, 0.62));
    vec3 L2 = normalize(vec3(-0.55, -0.32, 0.58));

    float ndl = max(0.0, dot(N, L));
    float fill = max(0.0, dot(N, L2)) * 0.18;
    float rawWrap = max(0.0, (dot(N, L) + 0.60) / 1.60);
    float wrap = mix(0.68, 1.0, smoothstep(0.32, 0.68, rawWrap));

    vec3 H = normalize(L + V);
    float bodyMask = smoothstep(0.18, 0.62, vDepth);
    float spec = smoothstep(0.84, 0.94, dot(N, H)) * mix(0.03, 0.11 + uIrid * 0.09, bodyMask);

    float ndv = max(0.0, dot(N, V));
    float fres = pow(1.0 - ndv, 3.0);
    float caustic = pow(sin(vWorldPos.x * 5.2 + uTime * 1.9 + sin(vWorldPos.z * 4.0 - uTime * 1.1)) * cos(vWorldPos.z * 4.8 - uTime * 1.4) * 0.5 + 0.5, 4.2);
    float dorsalLight = smoothstep(-0.15, 0.75, N.y);
    float sssFin = (1.0 - bodyMask) * (0.11 + 0.08 * max(0.0, dot(N, L)));

    vec3 col = baseRgb * (0.78 + 0.24 * wrap + 0.12 * ndl + fill * 0.30 + sssFin);
    float baseLuma = dot(col, vec3(0.299, 0.587, 0.114));
    float satBoost = mix(0.95, 1.32, clamp((uColorRichness - 0.65) / 0.70, 0.0, 1.0));
    col = clamp(mix(vec3(baseLuma), col, satBoost), 0.0, 1.0);
    col = mix(col, col * col * (3.0 - 2.0 * col), 0.16);

    vec3 iridTint = mix(col, vec3(0.50, 0.92, 1.0), 0.38);
    col += iridTint * (fres * (0.05 + uIrid * 0.08) * (0.45 + 0.55 * bodyMask));
    vec3 causticCol = mix(vec3(0.72, 0.96, 1.0), vec3(1.0, 0.90, 0.62), uKetapang * 0.7);
    col += vec3(1.0, 0.98, 0.94) * spec + causticCol * (caustic * dorsalLight * 0.065);

    // Beer-Lambert underwater depth absorption
    vec3 waterFog = mix(vec3(0.08, 0.30, 0.42), vec3(0.24, 0.20, 0.10), uKetapang);
    col = mix(col, waterFog, clamp(uDepthTint * 0.65, 0.0, 0.28));

    if (vGillMask > 0.02) {
        float gillCrease = smoothstep(0.74, 0.70, vUv.x) * smoothstep(0.66, 0.72, vUv.x);
        col = mix(col, vec3(0.56, 0.04, 0.09), clamp(vGillMask * (0.34 + 0.42 * gillCrease), 0.0, 0.85));
    }

    if (uMutantPrism > 0.02) {
        float pPhase = vUv.x * 12.0 + vUv.y * 7.0 - uTime * 1.8 + vWaveSlope * 0.5;
        vec3 bragg = 0.5 + 0.5 * cos(pPhase + vec3(0.0, 2.09, 4.18));
        col += bragg * uMutantPrism * 0.13 * (0.35 + (1.0 - bodyMask) * 0.65);
    }

    if (uRarityAura > 0.05) {
        float edgeMask = (1.0 - bodyMask) * smoothstep(0.06, 0.88, 1.0 - vUv.x * 0.30);
        float pulse = 0.72 + 0.28 * sin(uTime * 3.1 + vUv.x * 5.5);
        vec3 auraCol = uRarityAura >= 1.25
            ? vec3(0.22, 0.95, 1.0)
            : uRarityAura >= 0.9
                ? vec3(1.0, 0.84, 0.28)
                : uRarityAura >= 0.6
                    ? vec3(0.76, 0.38, 1.0)
                    : vec3(0.28, 0.68, 1.0);
        col += auraCol * uRarityAura * 0.13 * edgeMask * pulse;
    }

    if (uMythicElement > 0.5) {
        // Thin, delicate elemental aura along fin edges & silhouette per Mythic type
        vec3 elemAuraCol = uMythicElement < 1.5
            ? vec3(0.14, 0.82, 0.98)
            : uMythicElement < 2.5
                ? vec3(1.0, 0.90, 0.56)
                : vec3(0.84, 0.44, 0.96);
        float elemFlow = 0.5 + 0.5 * sin(vUv.x * 14.0 - uTime * 3.6 + vUv.y * 9.0);
        float elemArc = smoothstep(0.64, 0.98, elemFlow);
        float finEdge = (1.0 - bodyMask) * smoothstep(0.04, 0.85, 1.0 - vUv.x * 0.22);
        col += elemAuraCol * (finEdge * (0.07 + 0.14 * elemArc) + fres * 0.10 * (0.65 + 0.35 * sin(uTime * 3.0)));
    }

    if (uSelected > 0.01) {
        float selPulse = 0.78 + 0.22 * sin(uTime * 2.8 + vUv.x * 3.0);
        col += vec3(1.0, 0.86, 0.36) * uSelected * (0.09 * (1.0 - bodyMask) + 0.14 * fres) * selPulse;
    }

    if (uStressPallor < -0.01) {
        col *= (1.0 + abs(uStressPallor) * 0.45);
        col = mix(col, col * col * 1.18, 0.14);
    } else if (uStressPallor > 0.01) {
        float gray = dot(col, vec3(0.299, 0.587, 0.114));
        col = mix(col, vec3(gray * 1.12), uStressPallor);
    }

    if (uDisease > 0.5) {
        if (uDisease < 1.5) {
            float edgeWear = smoothstep(0.32, 0.04, bodyMask) * (0.5 + 0.5 * sin(vUv.x * 46.0 + vUv.y * 38.0));
            col = mix(col, vec3(0.42, 0.36, 0.30), edgeWear * 0.65);
        } else if (uDisease < 2.5) {
            vec2 cell = fract(vUv * vec2(26.0, 19.0)) - 0.5;
            float nHash = fract(sin(dot(floor(vUv * vec2(26.0, 19.0)), vec2(12.9898, 78.233))) * 43758.5453);
            float spot = step(0.76, nHash) * smoothstep(0.34, 0.14, length(cell));
            col = mix(col, vec3(0.97, 0.98, 1.0), spot * 0.88);
        } else if (uDisease < 3.5) {
            float dust = fract(sin(dot(floor(vUv * vec2(44.0, 32.0)), vec2(39.346, 11.135))) * 29384.12);
            col = mix(col, vec3(0.78, 0.64, 0.22), step(0.55, dust) * 0.42);
        } else {
            float bellyMask = smoothstep(0.45, 0.90, bodyMask);
            col = mix(col, vec3(0.74, 0.72, 0.64), bellyMask * 0.36);
        }
    }

    col += col * (fres * uFlare * 0.08 + uFlare * 0.04);
    col *= mix(vec3(1.0), vec3(1.0, 0.94, 0.82), clamp(uKetapang, 0.0, 1.0) * 0.45);
    col = mix(col, vec3(0.07, 0.22, 0.28), clamp(uDepthTint, 0.0, 0.06));
    col *= mix(0.68, 1.0, edgeTone);

    fragColor = vec4(col, tex.a);
}
"""

    const val SIMPLE_QUAD_VERT = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec2 aUv;
uniform mat4 uMVP;
out vec2 vUv;
void main() {
    vUv = aUv;
    gl_Position = uMVP * vec4(aPosition, 1.0);
}
"""

    const val WATER_BACKDROP_FRAG = """#version 300 es
precision highp float;
uniform float uTime;
uniform float uKetapang;
in vec2 vUv;
out vec4 fragColor;
void main() {
    vec3 topClean = vec3(0.42, 0.84, 0.90);
    vec3 midClean = vec3(0.16, 0.50, 0.61);
    vec3 botClean = vec3(0.07, 0.24, 0.34);
    vec3 topTea = vec3(0.62, 0.56, 0.31);
    vec3 midTea = vec3(0.36, 0.30, 0.16);
    vec3 botTea = vec3(0.16, 0.12, 0.07);
    vec3 top = mix(topClean, topTea, uKetapang);
    vec3 mid = mix(midClean, midTea, uKetapang);
    vec3 bot = mix(botClean, botTea, uKetapang);
    vec3 col = mix(bot, mid, smoothstep(0.0, 0.55, vUv.y));
    col = mix(col, top, smoothstep(0.48, 1.0, vUv.y));

    float hill1 = 0.28 + 0.08 * sin(vUv.x * 7.2 + 0.6) + 0.04 * cos(vUv.x * 16.0);
    float inHill1 = 1.0 - smoothstep(hill1 - 0.025, hill1 + 0.025, vUv.y);
    float farWeed = hill1 + 0.14 * (0.5 + 0.5 * sin(vUv.x * 46.0 + sin(vUv.y * 8.0 + uTime * 0.7) * 0.6));
    float inFarWeed = (1.0 - smoothstep(farWeed - 0.04, farWeed + 0.03, vUv.y)) * smoothstep(0.05, 0.42, vUv.y);
    vec3 hillCol = mix(vec3(0.08, 0.28, 0.34), vec3(0.20, 0.18, 0.10), uKetapang);
    vec3 weedCol = mix(vec3(0.10, 0.36, 0.35), vec3(0.24, 0.25, 0.12), uKetapang);
    col = mix(col, weedCol, inFarWeed * 0.34);
    col = mix(col, hillCol, inHill1 * 0.46);

    float ray1 = sin(vUv.x * 18.0 - vUv.y * 6.0 + uTime * 0.80) * 0.5 + 0.5;
    float ray2 = sin(vUv.x * 10.5 - vUv.y * 3.5 - uTime * 0.42) * 0.5 + 0.5;
    float shaft = pow(ray1, 3.2) * 0.13 + pow(ray2, 2.2) * 0.08;
    col += vec3(0.16, 0.23, 0.21) * shaft * smoothstep(0.14, 0.96, vUv.y);
    float surfRipple = pow(sin(vUv.x * 28.0 + uTime * 1.9) * 0.5 + 0.5, 4.0) * smoothstep(0.84, 0.98, vUv.y);
    col += vec3(0.18, 0.24, 0.22) * surfRipple;

    fragColor = vec4(col, 1.0);
}
"""

    const val CAUSTIC_FRAG = """#version 300 es
precision highp float;
uniform float uTime;
uniform float uKetapang;
in vec2 vUv;
out vec4 fragColor;
void main() {
    vec2 p = vUv * vec2(18.0, 6.2);
    float c1 = sin(p.x * 2.2 + uTime * 1.3 + sin(p.y * 1.8 - uTime * 0.9));
    float c2 = cos(p.y * 2.4 - uTime * 1.1 + cos(p.x * 1.7 + uTime * 0.8));
    float web = pow(clamp(1.0 - abs(c1 + c2) * 0.65, 0.0, 1.0), 4.2);
    vec3 col = mix(vec3(0.42, 0.92, 0.98), vec3(0.95, 0.82, 0.44), uKetapang * 0.75);
    float fade = smoothstep(0.05, 0.35, vUv.y) * (1.0 - smoothstep(0.75, 0.98, vUv.y));
    fragColor = vec4(col, web * 0.24 * fade);
}
"""

    const val LIT_PROP_VERT = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec2 aUv;
layout(location = 2) in vec3 aNormal;
uniform mat4 uMVP;
uniform mat4 uModel;
uniform mat3 uNormalMat;
uniform vec2 uUvRepeat;
uniform float uUvRotate;
out vec2 vUv;
out vec3 vNormal;
out vec3 vWorldPos;
void main() {
    vec2 uv = aUv;
    if (abs(uUvRotate) > 0.01) {
        float c = cos(uUvRotate);
        float s = sin(uUvRotate);
        uv = vec2(uv.x * c - uv.y * s, uv.x * s + uv.y * c);
    }
    vUv = uv * uUvRepeat;
    vNormal = normalize(uNormalMat * aNormal);
    vWorldPos = (uModel * vec4(aPosition, 1.0)).xyz;
    gl_Position = uMVP * vec4(aPosition, 1.0);
}
"""

    const val LIT_PROP_FRAG = """#version 300 es
precision highp float;
uniform sampler2D uMap;
uniform float uUseTex;
uniform vec4 uColor;
uniform float uAlphaTest;
uniform float uLightBoost;
uniform float uTime;
uniform float uKetapang;
in vec2 vUv;
in vec3 vNormal;
in vec3 vWorldPos;
out vec4 fragColor;
void main() {
    vec4 tex = uUseTex > 0.5 ? texture(uMap, vUv) : vec4(1.0);
    float alpha = tex.a * uColor.a;
    if (uAlphaTest > 0.01 && alpha < uAlphaTest) discard;
    vec3 N = normalize(vNormal);
    vec3 L = normalize(vec3(0.35, 0.85, 0.55));
    float ndl = abs(dot(N, L));
    float ao = mix(0.80, 1.0, smoothstep(-1.60, -1.02, vWorldPos.y));
    vec3 lit = (tex.rgb * uColor.rgb) * (0.56 + 0.48 * ndl + uLightBoost * 0.28) * ao;

    // Animated sun caustics projected onto upward-facing sand, rocks, wood, and leaves
    float c1 = sin(vWorldPos.x * 4.4 + uTime * 1.35 + sin(vWorldPos.z * 3.2 - uTime * 0.85));
    float c2 = cos(vWorldPos.z * 4.8 - uTime * 1.15 + cos(vWorldPos.x * 3.6 + uTime * 0.75));
    float causticWeb = pow(clamp(1.0 - abs(c1 + c2) * 0.62, 0.0, 1.0), 4.0);
    float upMask = smoothstep(-0.1, 0.85, N.y);
    vec3 causticCol = mix(vec3(0.45, 0.90, 0.98), vec3(0.96, 0.84, 0.48), uKetapang * 0.75);
    lit += causticCol * (causticWeb * upMask * 0.14);

    // Balanced underwater Beer-Lambert depth fog
    float depthFog = smoothstep(-0.25, -3.75, vWorldPos.z) * 0.42;
    vec3 waterCol = mix(vec3(0.09, 0.34, 0.44), vec3(0.24, 0.20, 0.10), uKetapang);
    lit = mix(lit, waterCol, depthFog);

    fragColor = vec4(lit, alpha);
}
"""

    const val WATER_SURFACE_FRAG = """#version 300 es
precision highp float;
uniform float uTime;
uniform float uKetapang;
in vec2 vUv;
out vec4 fragColor;
void main() {
    float wave1 = sin(vUv.x * 26.0 + uTime * 2.1 + sin(vUv.y * 12.0 - uTime * 1.4));
    float wave2 = cos(vUv.x * 16.0 - uTime * 1.6 + vUv.y * 18.0);
    float crest = pow(clamp((wave1 + wave2) * 0.25 + 0.5, 0.0, 1.0), 3.6);
    float frontMeniscus = smoothstep(0.0, 0.16, vUv.y) * (1.0 - smoothstep(0.32, 0.95, vUv.y));
    vec3 surfCol = mix(vec3(0.62, 0.94, 1.0), vec3(0.92, 0.84, 0.56), uKetapang * 0.65);
    float alpha = (0.10 + crest * 0.24) * (0.45 + 0.55 * frontMeniscus);
    fragColor = vec4(surfCol * (0.85 + crest * 0.45), alpha);
}
"""

    const val GOD_RAY_FRAG = """#version 300 es
precision highp float;
uniform float uTime;
uniform float uKetapang;
in vec2 vUv;
out vec4 fragColor;
void main() {
    float beam = sin(vUv.x * 3.14159);
    float shimmer = 0.72 + 0.28 * sin(uTime * 1.15 + vUv.x * 6.0 - vUv.y * 2.5);
    float vertFade = smoothstep(0.0, 0.22, vUv.y) * smoothstep(1.0, 0.25, 1.0 - vUv.y);
    vec3 rayCol = mix(vec3(0.54, 0.94, 1.0), vec3(0.96, 0.84, 0.48), uKetapang * 0.70);
    fragColor = vec4(rayCol, pow(max(0.0, beam), 1.8) * vertFade * shimmer * 0.11);
}
"""

    const val UNLIT_COLOR_FRAG = """#version 300 es
precision highp float;
uniform sampler2D uMap;
uniform float uUseTex;
uniform vec4 uColor;
in vec2 vUv;
out vec4 fragColor;
void main() {
    vec4 tex = uUseTex > 0.5 ? texture(uMap, vUv) : vec4(1.0);
    float alpha = tex.a * uColor.a;
    if (alpha < 0.01) discard;
    fragColor = vec4(tex.rgb * uColor.rgb, alpha);
}
"""

    fun compileProgram(vertSrc: String, fragSrc: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertSrc)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragSrc)
        if (vs == 0 || fs == 0) return 0
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vs)
        GLES30.glAttachShader(prog, fs)
        GLES30.glLinkProgram(prog)
        val status = IntArray(1)
        GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Program link error: ${GLES30.glGetProgramInfoLog(prog)}")
            GLES30.glDeleteProgram(prog)
            return 0
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val s = GLES30.glCreateShader(type)
        GLES30.glShaderSource(s, src)
        GLES30.glCompileShader(s)
        val status = IntArray(1)
        GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "Shader compile error: ${GLES30.glGetShaderInfoLog(s)}")
            GLES30.glDeleteShader(s)
            return 0
        }
        return s
    }
}
