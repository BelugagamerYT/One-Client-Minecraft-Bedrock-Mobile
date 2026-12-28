#include "oneclient_features.hpp"

#include <algorithm>
#include <cctype>
#include <cmath>
#include <iomanip>
#include <numeric>
#include <sstream>

namespace oneclient {

// ---- FpsTracker ----
FpsTracker::FpsTracker(std::size_t maxSamples) : maxSamples_(maxSamples) {}

void FpsTracker::pushFrameTimeNs(int64_t deltaNs) {
    if (deltaNs <= 0) return;
    const double ms = static_cast<double>(deltaNs) / 1'000'000.0;
    frameMs_.push_back(std::clamp(ms, 0.5, 1000.0));
    while (frameMs_.size() > maxSamples_) {
        frameMs_.pop_front();
    }
}

FpsMetrics FpsTracker::metrics() const {
    if (frameMs_.empty()) {
        return {0, 0, 0, 0};
    }
    const double avgMs = std::accumulate(frameMs_.begin(), frameMs_.end(), 0.0) /
        static_cast<double>(frameMs_.size());
    std::vector<double> sorted(frameMs_.begin(), frameMs_.end());
    std::sort(sorted.begin(), sorted.end());

    const double minMs = sorted.front();
    const double maxMs = sorted.back();
    const std::size_t p99Idx = std::min(
        sorted.size() - 1,
        static_cast<std::size_t>(sorted.size() * 0.99)
    );
    const double p99Ms = sorted[p99Idx];

    return FpsMetrics{
        static_cast<int>(std::lround(1000.0 / avgMs)),
        static_cast<int>(std::lround(1000.0 / maxMs)),
        static_cast<int>(std::lround(1000.0 / minMs)),
        static_cast<int>(std::lround(1000.0 / p99Ms)),
    };
}

void FpsTracker::reset() {
    frameMs_.clear();
}

// ---- CpsCounter ----
void CpsCounter::prune(int64_t nowMs) {
    while (!clicksMs_.empty() && (nowMs - clicksMs_.front()) > 1000) {
        clicksMs_.pop_front();
    }
}

void CpsCounter::recordClick(int64_t timestampMs) {
    clicksMs_.push_back(timestampMs);
    prune(timestampMs);
}

int CpsCounter::currentCps(int64_t nowMs) {
    prune(nowMs);
    return static_cast<int>(clicksMs_.size());
}

void CpsCounter::reset() {
    clicksMs_.clear();
}

// ---- ComboTracker ----
ComboTracker::ComboTracker(int64_t timeoutMs) : timeoutMs_(timeoutMs) {}

int ComboTracker::recordHit(int64_t nowMs) {
    if (lastHitMs_ == 0 || (nowMs - lastHitMs_) > timeoutMs_) {
        combo_ = 1;
    } else {
        ++combo_;
    }
    lastHitMs_ = nowMs;
    return combo_;
}

int ComboTracker::currentCombo(int64_t nowMs) {
    if (lastHitMs_ != 0 && (nowMs - lastHitMs_) > timeoutMs_) {
        combo_ = 0;
    }
    return combo_;
}

void ComboTracker::reset() {
    combo_ = 0;
    lastHitMs_ = 0;
}

// ---- ReachEstimator ----
void ReachEstimator::recordSample(float blocks) {
    const float clamped = std::clamp(blocks, 0.0f, 6.0f);
    if (!initialized_) {
        smoothed_ = clamped;
        initialized_ = true;
    } else {
        smoothed_ = smoothed_ * 0.72f + clamped * 0.28f;
    }
}

float ReachEstimator::smoothedReach() const {
    return smoothed_;
}

void ReachEstimator::reset() {
    initialized_ = false;
    smoothed_ = 0.0f;
}

// ---- SessionClock ----
void SessionClock::start(int64_t epochMs) {
    startMs_ = epochMs;
}

std::string SessionClock::formatElapsed(int64_t nowMs) const {
    if (startMs_ <= 0 || nowMs <= startMs_) return "00:00";
    const int64_t totalSec = (nowMs - startMs_) / 1000;
    const int64_t hrs = totalSec / 3600;
    const int64_t mins = (totalSec % 3600) / 60;
    const int64_t secs = totalSec % 60;
    std::ostringstream oss;
    if (hrs > 0) {
        oss << std::setfill('0') << std::setw(2) << hrs << ":";
    }
    oss << std::setfill('0') << std::setw(2) << mins << ":"
        << std::setfill('0') << std::setw(2) << secs;
    return oss.str();
}

// ---- CompassHeading ----
int CompassHeading::normalizeDegrees(float rawDegrees) {
    int deg = static_cast<int>(std::lround(rawDegrees)) % 360;
    if (deg < 0) deg += 360;
    return deg;
}

std::string CompassHeading::toCardinal(int normalizedDegrees) {
    const int deg = normalizeDegrees(static_cast<float>(normalizedDegrees));
    if (deg < 23 || deg >= 338) return "N";
    if (deg < 68) return "NE";
    if (deg < 113) return "E";
    if (deg < 158) return "SE";
    if (deg < 203) return "S";
    if (deg < 248) return "SW";
    if (deg < 293) return "W";
    return "NW";
}

// ---- CrosshairBuilder ----
CrosshairGeometry CrosshairBuilder::build(
    CrosshairStyle style,
    float cx,
    float cy,
    float sizePx,
    float gapPx
) {
    CrosshairGeometry geo;
    const float half = sizePx * 0.5f;
    switch (style) {
        case CrosshairStyle::PLUS:
            geo.lines.push_back({cx - half, cy, cx - gapPx, cy});
            geo.lines.push_back({cx + gapPx, cy, cx + half, cy});
            geo.lines.push_back({cx, cy - half, cx, cy - gapPx});
            geo.lines.push_back({cx, cy + gapPx, cx, cy + half});
            geo.circles.push_back({cx, cy, 1.8f, true});
            break;
        case CrosshairStyle::DOT:
            geo.circles.push_back({cx, cy, std::clamp(sizePx * 0.22f, 2.5f, 6.0f), true});
            break;
        case CrosshairStyle::T_SHAPE:
            geo.lines.push_back({cx - half, cy, cx - gapPx, cy});
            geo.lines.push_back({cx + gapPx, cy, cx + half, cy});
            geo.lines.push_back({cx, cy + gapPx, cx, cy + half});
            geo.circles.push_back({cx, cy, 1.6f, true});
            break;
        case CrosshairStyle::CIRCLE:
            geo.circles.push_back({cx, cy, half * 0.78f, false});
            geo.circles.push_back({cx, cy, 1.4f, true});
            break;
    }
    return geo;
}

// ---- EdgeSnapper ----
SnapResult EdgeSnapper::clamp(int x, int y, int width, int height, int screenW, int screenH) {
    const int maxX = std::max(0, screenW - width);
    const int maxY = std::max(0, screenH - height);
    return {std::clamp(x, 0, maxX), std::clamp(y, 0, maxY)};
}

SnapResult EdgeSnapper::snapToEdge(
    int x,
    int y,
    int width,
    int height,
    int screenW,
    int screenH,
    int marginPx
) {
    const auto clamped = clamp(x, y, width, height, screenW, screenH);
    const int centerX = clamped.x + (width / 2);
    const int targetX = (centerX < screenW / 2)
        ? marginPx
        : std::max(marginPx, screenW - width - marginPx);
    return {targetX, clamped.y};
}

// ---- NametagFormatter ----
std::string NametagFormatter::sanitize(const std::string& raw, std::size_t maxLen) {
    std::string out;
    out.reserve(std::min(raw.size(), maxLen));
    for (unsigned char c : raw) {
        if (std::isalnum(c) || c == '_' || c == '-' || c == ' ') {
            out.push_back(static_cast<char>(c));
            if (out.size() >= maxLen) break;
        }
    }
    while (!out.empty() && out.front() == ' ') out.erase(out.begin());
    while (!out.empty() && out.back() == ' ') out.pop_back();
    return out.empty() ? "OnePlayer" : out;
}

std::string NametagFormatter::format(const std::string& rankBadge, const std::string& rawName) {
    const std::string clean = sanitize(rawName);
    if (rankBadge.empty()) return clean;
    return "[" + rankBadge + "] " + clean;
}

// ---- BedrockLaunchRouter ----
std::string BedrockLaunchRouter::normalLaunchUri() {
    return "minecraft://";
}

std::string BedrockLaunchRouter::urlEncode(const std::string& input) {
    std::ostringstream oss;
    for (unsigned char c : input) {
        if (std::isalnum(c) || c == '-' || c == '_' || c == '.' || c == '~') {
            oss << static_cast<char>(c);
        } else {
            oss << '%' << std::uppercase << std::hex << std::setw(2) << std::setfill('0')
                << static_cast<int>(c);
        }
    }
    return oss.str();
}

std::string BedrockLaunchRouter::serverJoinUri(
    const std::string& serverName,
    const std::string& host,
    int port
) {
    const int safePort = (port > 0 && port <= 65535) ? port : 19132;
    return "minecraft://?addExternalServer=" + urlEncode(serverName) + "|" + host + ":" + std::to_string(safePort);
}

// ---- AutoGgController ----
AutoGgController::AutoGgController(int64_t cooldownMs) : cooldownMs_(cooldownMs) {}

bool AutoGgController::canTrigger(int64_t nowMs) const {
    return lastTriggeredMs_ == 0 || (nowMs - lastTriggeredMs_) >= cooldownMs_;
}

std::string AutoGgController::trigger(int64_t nowMs) {
    if (!canTrigger(nowMs)) return "";
    lastTriggeredMs_ = nowMs;
    return "gg";
}

// ---- KeystrokesState ----
void KeystrokesState::setKey(KeyBit key, bool pressed) {
    if (pressed) {
        mask_ |= static_cast<uint32_t>(key);
    } else {
        mask_ &= ~static_cast<uint32_t>(key);
    }
}

bool KeystrokesState::isPressed(KeyBit key) const {
    return (mask_ & static_cast<uint32_t>(key)) != 0;
}

uint32_t KeystrokesState::bitmask() const {
    return mask_;
}

} // namespace oneclient
