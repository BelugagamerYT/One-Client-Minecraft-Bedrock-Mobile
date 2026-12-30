#include <pl/Mod.hpp>
#include <pl/ModMenu.hpp>

#include <string_view>

namespace {

constexpr std::string_view kModuleId = "oneclient.core";
constexpr std::string_view kEnabledKey = "clientEnabled";

class OneClientMod {
public:
    OneClientMod() : self(*ll::mod::NativeMod::current()) {}

    bool load() {
        self.getLogger().info("ONE CLIENT native module loaded through LeviLauncher Preloader.");
        self.getLogger().info("This is the integration bootstrap; game features are not enabled yet.");
        return true;
    }

    bool enable() {
        const bool registered =
            pl::modmenu::ModuleBuilder(kModuleId, "ONE CLIENT")
                .modId(self.getId())
                .description("ONE CLIENT Bedrock native integration")
                .defaultEnabled(true)
                .config(kEnabledKey, "Enable client features",
                        pl::modmenu::ConfigType::Toggle, "true")
                .onConfigChanged(onConfigChanged)
                .registerModule();

        if (registered) {
            self.getLogger().info("Registered ONE CLIENT module in the in-game Mod Menu.");
        } else {
            self.getLogger().error("Failed to register ONE CLIENT Mod Menu module.");
        }
        return registered;
    }

    bool disable() {
        pl::modmenu::unregisterModule(kModuleId);
        self.getLogger().info("ONE CLIENT native module disabled.");
        return true;
    }

    bool unload() {
        pl::modmenu::unregisterModule(kModuleId);
        self.getLogger().info("ONE CLIENT native module unloaded.");
        return true;
    }

private:
    ll::mod::NativeMod& self;

    static void onConfigChanged(std::string_view moduleId,
                                std::string_view key,
                                std::string_view value) {
        if (moduleId != kModuleId || key != kEnabledKey) {
            return;
        }
        OneClientMod::instance().self.getLogger().info(
            "Client feature toggle changed to {}", value);
    }

    static OneClientMod& instance() {
        static OneClientMod mod;
        return mod;
    }
};

} // namespace

PL_REGISTER_MOD(OneClientMod, OneClientMod::instance())
