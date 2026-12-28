#include "oneconfig_engine.hpp"

#include <algorithm>
#include <sstream>

namespace oneconfig {

OneConfigEngine::OneConfigEngine() {
    registerDefaultMods();
    applyProfile("pvp");
}

void OneConfigEngine::registerDefaultMods() {
    const std::vector<ModEntry> defaults = {
        {"fps_hud", "FPS Monitor", Category::HUD, true, 0.92f, 1.0f},
        {"ping_hud", "Ping Display", Category::HUD, true, 0.92f, 1.0f},
        {"cps_hud", "CPS Counter", Category::HUD, false, 0.92f, 1.0f},
        {"session_timer", "Session Timer", Category::HUD, true, 0.92f, 1.0f},
        {"battery_hud", "Battery & Temp", Category::HUD, false, 0.92f, 1.0f},
        {"memory_hud", "RAM Telemetry", Category::HUD, false, 0.92f, 1.0f},
        {"armor_hud", "Armor Status", Category::HUD, false, 0.92f, 1.0f},
        {"reach_hud", "Reach Display", Category::HUD, false, 0.92f, 1.0f},
        {"combo_hud", "Combo Counter", Category::HUD, false, 0.92f, 1.0f},
        {"crosshair", "Custom Crosshair", Category::VISUAL, true, 0.92f, 1.0f},
        {"keystrokes", "Keystrokes HUD", Category::VISUAL, false, 0.92f, 1.0f},
        {"clock_hud", "System Clock", Category::VISUAL, false, 0.92f, 1.0f},
        {"fullbright", "Fullbright Profile", Category::VISUAL, false, 0.92f, 1.0f},
        {"zoom_helper", "Zoom Guide", Category::VISUAL, false, 0.92f, 1.0f},
        {"no_hurt_cam", "No Hurt Cam Preset", Category::VISUAL, false, 0.92f, 1.0f},
        {"motion_blur", "Motion Blur Preset", Category::VISUAL, false, 0.92f, 1.0f},
        {"compass_hud", "Heading Compass", Category::CONTROL, false, 0.92f, 1.0f},
        {"keybind_badge", "R-SHIFT Keybind Bar", Category::CONTROL, true, 0.92f, 1.0f},
        {"toggle_sprint", "Toggle Sprint Preset", Category::CONTROL, false, 0.92f, 1.0f},
        {"auto_gg", "Auto GG Preset", Category::CONTROL, false, 0.92f, 1.0f},
    };

    for (const auto& mod : defaults) {
        mods_[mod.id] = mod;
        order_.push_back(mod.id);
    }
}

bool OneConfigEngine::setModEnabled(const std::string& modId, bool enabled) {
    auto it = mods_.find(modId);
    if (it == mods_.end()) {
        return false;
    }
    it->second.enabled = enabled;
    return true;
}

bool OneConfigEngine::isModEnabled(const std::string& modId) const {
    auto it = mods_.find(modId);
    return it != mods_.end() && it->second.enabled;
}

void OneConfigEngine::applyProfile(const std::string& profileId) {
    activeProfile_ = profileId;
    for (auto& [_, entry] : mods_) {
        entry.enabled = false;
    }

    std::vector<std::string> enabledIds;
    if (profileId == "pvp") {
        enabledIds = {"fps_hud", "ping_hud", "cps_hud", "crosshair", "session_timer", "keybind_badge"};
    } else if (profileId == "survival") {
        enabledIds = {"clock_hud", "battery_hud", "compass_hud", "fullbright", "session_timer"};
    } else {
        enabledIds = {"fps_hud", "memory_hud", "battery_hud", "session_timer", "clock_hud", "keystrokes"};
    }

    for (const auto& id : enabledIds) {
        setModEnabled(id, true);
    }
}

void OneConfigEngine::setGlobalOpacity(float opacity) {
    globalOpacity_ = std::clamp(opacity, 0.35f, 1.0f);
    for (auto& [_, entry] : mods_) {
        entry.opacity = globalOpacity_;
    }
}

void OneConfigEngine::setGlobalScale(float scale) {
    globalScale_ = std::clamp(scale, 0.8f, 1.35f);
    for (auto& [_, entry] : mods_) {
        entry.scale = globalScale_;
    }
}

std::size_t OneConfigEngine::activeModCount() const {
    std::size_t count = 0;
    for (const auto& [_, entry] : mods_) {
        if (entry.enabled) ++count;
    }
    return count;
}

std::size_t OneConfigEngine::totalModCount() const {
    return mods_.size();
}

std::string OneConfigEngine::activeProfile() const {
    return activeProfile_;
}

std::string OneConfigEngine::serializeJson() const {
    std::ostringstream out;
    out << "{\"profile\":\"" << activeProfile_
        << "\",\"opacity\":" << globalOpacity_
        << ",\"scale\":" << globalScale_
        << ",\"mods\":{";
    for (std::size_t i = 0; i < order_.size(); ++i) {
        const auto& mod = mods_.at(order_[i]);
        out << "\"" << mod.id << "\":" << (mod.enabled ? "true" : "false");
        if (i + 1 < order_.size()) out << ",";
    }
    out << "}}";
    return out.str();
}

bool OneConfigEngine::loadJson(const std::string& json) {
    if (json.empty()) return false;
    for (const auto& id : order_) {
        const std::string key = "\"" + id + "\":";
        const auto pos = json.find(key);
        if (pos == std::string::npos) continue;
        const auto valPos = pos + key.size();
        mods_[id].enabled = (json.compare(valPos, 4, "true") == 0);
    }
    return true;
}

} // namespace oneconfig
