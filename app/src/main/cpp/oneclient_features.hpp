#pragma once

#include <cstdint>
#include <deque>
#include <string>
#include <vector>

namespace oneclient {

enum class CrosshairStyle : uint8_t {
    PLUS = 0,
    DOT = 1,
    T_SHAPE = 2,
    CIRCLE = 3,
};

struct LineSegment {
    float x1;
    float y1;
    float x2;
    float y2;
};

struct CirclePrimitive {
    float cx;
    float cy;
    float radius;
    bool filled;
};

struct CrosshairGeometry {
    std::vector<LineSegment> lines;
    std::vector<CirclePrimitive> circles;
};

struct FpsMetrics {
    int currentFps;
    int minFps;
    int maxFps;
    int onePercentLow;
};

struct SnapResult {
    int x;
    int y;
};

/**
 * Rolling frame-time FPS monitor (average, min, max, 1% low).
 */
class FpsTracker {
public:
    explicit FpsTracker(std::size_t maxSamples = 120);
    void pushFrameTimeNs(int64_t deltaNs);
    FpsMetrics metrics() const;
    void reset();

private:
    std::size_t maxSamples_;
    std::deque<double> frameMs_;
};

/**
 * Sliding 1-second CPS (clicks/taps per second) counter.
 */
class CpsCounter {
public:
    void recordClick(int64_t timestampMs);
    int currentCps(int64_t nowMs);
    void reset();

private:
    void prune(int64_t nowMs);
    std::deque<int64_t> clicksMs_;
};

/**
 * Combat hit-streak combo counter with automatic idle timeout reset.
 */
class ComboTracker {
public:
    explicit ComboTracker(int64_t timeoutMs = 2500);
    int recordHit(int64_t nowMs);
    int currentCombo(int64_t nowMs);
    void reset();

private:
    int64_t timeoutMs_;
    int64_t lastHitMs_{0};
    int combo_{0};
};

/**
 * Exponential moving average reach display tracker.
 */
class ReachEstimator {
public:
    void recordSample(float blocks);
    float smoothedReach() const;
    void reset();

private:
    bool initialized_{false};
    float smoothed_{0.0f};
};

/**
 * Elapsed session clock formatter (MM:SS or HH:MM:SS).
 */
class SessionClock {
public:
    void start(int64_t epochMs);
    std::string formatElapsed(int64_t nowMs) const;

private:
    int64_t startMs_{0};
};

/**
 * Cardinal heading calculator from raw sensor azimuth.
 */
class CompassHeading {
public:
    static int normalizeDegrees(float rawDegrees);
    static std::string toCardinal(int normalizedDegrees);
};

/**
 * Pure C++ reticle geometry generator for OneClient's Custom Crosshair overlay.
 */
class CrosshairBuilder {
public:
    static CrosshairGeometry build(CrosshairStyle style, float cx, float cy, float sizePx, float gapPx);
};

/**
 * Floating R-SHIFT pill edge-snapping and viewport clamping physics.
 */
class EdgeSnapper {
public:
    static SnapResult clamp(int x, int y, int width, int height, int screenW, int screenH);
    static SnapResult snapToEdge(int x, int y, int width, int height, int screenW, int screenH, int marginPx);
};

/**
 * Nametag sanitization and rank prefix formatting.
 */
class NametagFormatter {
public:
    static std::string sanitize(const std::string& raw, std::size_t maxLen = 16);
    static std::string format(const std::string& rankBadge, const std::string& rawName);
};

/**
 * Bedrock launcher URI builder for normal game launch, direct deep link,
 * and official featured partner servers.
 */
class BedrockLaunchRouter {
public:
    static constexpr const char* kBedrockPackage = "com.mojang.minecraftpe";
    static std::string normalLaunchUri();
    static std::string serverJoinUri(const std::string& serverName, const std::string& host, int port);
    static std::string urlEncode(const std::string& input);
};

/**
 * Cooldown-guarded Auto GG quick-action state machine.
 */
class AutoGgController {
public:
    explicit AutoGgController(int64_t cooldownMs = 5000);
    bool canTrigger(int64_t nowMs) const;
    std::string trigger(int64_t nowMs);

private:
    int64_t cooldownMs_;
    int64_t lastTriggeredMs_{0};
};

/**
 * Movement & action keystroke bitmask state (W/A/S/D/Space/LMB/RMB/R-SHIFT).
 */
class KeystrokesState {
public:
    enum KeyBit : uint32_t {
        KEY_W = 1u << 0,
        KEY_A = 1u << 1,
        KEY_S = 1u << 2,
        KEY_D = 1u << 3,
        KEY_SPACE = 1u << 4,
        KEY_LMB = 1u << 5,
        KEY_RMB = 1u << 6,
        KEY_RSHIFT = 1u << 7,
    };

    void setKey(KeyBit key, bool pressed);
    bool isPressed(KeyBit key) const;
    uint32_t bitmask() const;

private:
    uint32_t mask_{0};
};

} // namespace oneclient
