#pragma once

#include <cstdint>
#include <string>
#include <unordered_map>
#include <vector>

namespace oneconfig {

enum class Category : uint8_t {
    HUD = 0,
    VISUAL = 1,
    CONTROL = 2,
};

struct ModEntry {
    std::string id;
    std::string name;
    Category category;
    bool enabled;
    float opacity;
    float scale;
};

/**
 * Pure C++20 implementation of the OneConfig state store, profile presets,
 * and deterministic JSON config serializer/deserializer for OneClient.
 */
class OneConfigEngine {
public:
    OneConfigEngine();

    bool setModEnabled(const std::string& modId, bool enabled);
    bool isModEnabled(const std::string& modId) const;
    void applyProfile(const std::string& profileId);
    void setGlobalOpacity(float opacity);
    void setGlobalScale(float scale);

    std::size_t activeModCount() const;
    std::size_t totalModCount() const;
    std::string activeProfile() const;

    std::string serializeJson() const;
    bool loadJson(const std::string& json);

private:
    void registerDefaultMods();

    std::string activeProfile_{"pvp"};
    float globalOpacity_{0.92f};
    float globalScale_{1.0f};
    std::unordered_map<std::string, ModEntry> mods_;
    std::vector<std::string> order_;
};

} // namespace oneconfig
