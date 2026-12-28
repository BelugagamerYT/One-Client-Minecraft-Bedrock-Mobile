#include <jni.h>
#include <mutex>
#include <string>

#include "oneconfig_engine.hpp"

namespace {
oneconfig::OneConfigEngine gEngine;
std::mutex gMutex;
} // namespace

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_data_OneConfigNative_nativeSetModEnabled(
    JNIEnv* env,
    jobject /* thiz */,
    jstring modId,
    jboolean enabled
) {
    if (modId == nullptr) return JNI_FALSE;
    const char* raw = env->GetStringUTFChars(modId, nullptr);
    std::lock_guard<std::mutex> lock(gMutex);
    const bool ok = gEngine.setModEnabled(raw, enabled == JNI_TRUE);
    env->ReleaseStringUTFChars(modId, raw);
    return ok ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_data_OneConfigNative_nativeApplyProfile(
    JNIEnv* env,
    jobject /* thiz */,
    jstring profileId
) {
    if (profileId == nullptr) return;
    const char* raw = env->GetStringUTFChars(profileId, nullptr);
    std::lock_guard<std::mutex> lock(gMutex);
    gEngine.applyProfile(raw);
    env->ReleaseStringUTFChars(profileId, raw);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeSerializeConfig(
    JNIEnv* env,
    jobject /* thiz */
) {
    std::lock_guard<std::mutex> lock(gMutex);
    const std::string json = gEngine.serializeJson();
    return env->NewStringUTF(json.c_str());
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeGetActiveCount(
    JNIEnv* /* env */,
    jobject /* thiz */
) {
    std::lock_guard<std::mutex> lock(gMutex);
    return static_cast<jint>(gEngine.activeModCount());
}
