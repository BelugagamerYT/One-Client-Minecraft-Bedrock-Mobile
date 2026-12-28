#include <jni.h>
#include <mutex>
#include <string>

#include "oneclient_features.hpp"

namespace {
std::mutex gFeatureMutex;
oneclient::FpsTracker gFpsTracker;
oneclient::CpsCounter gCpsCounter;
oneclient::ComboTracker gComboTracker;
oneclient::ReachEstimator gReachEstimator;
oneclient::SessionClock gSessionClock;
oneclient::AutoGgController gAutoGg;
oneclient::KeystrokesState gKeystrokes;
} // namespace

extern "C" JNIEXPORT void JNICALL
Java_com_example_data_OneConfigNative_nativeRecordFrameNs(JNIEnv*, jobject, jlong deltaNs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    gFpsTracker.pushFrameTimeNs(static_cast<int64_t>(deltaNs));
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeGetCurrentFps(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    return static_cast<jint>(gFpsTracker.metrics().currentFps);
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeRecordClickMs(JNIEnv*, jobject, jlong nowMs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    gCpsCounter.recordClick(static_cast<int64_t>(nowMs));
    return static_cast<jint>(gCpsCounter.currentCps(static_cast<int64_t>(nowMs)));
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeRecordHitMs(JNIEnv*, jobject, jlong nowMs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    return static_cast<jint>(gComboTracker.recordHit(static_cast<int64_t>(nowMs)));
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_example_data_OneConfigNative_nativeRecordReach(JNIEnv*, jobject, jfloat blocks) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    gReachEstimator.recordSample(blocks);
    return gReachEstimator.smoothedReach();
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_data_OneConfigNative_nativeStartSession(JNIEnv*, jobject, jlong epochMs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    gSessionClock.start(static_cast<int64_t>(epochMs));
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeFormatSession(JNIEnv* env, jobject, jlong nowMs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    const std::string formatted = gSessionClock.formatElapsed(static_cast<int64_t>(nowMs));
    return env->NewStringUTF(formatted.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeCardinalForDegrees(JNIEnv* env, jobject, jint degrees) {
    const std::string cardinal = oneclient::CompassHeading::toCardinal(degrees);
    return env->NewStringUTF(cardinal.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeFormatNametag(
    JNIEnv* env,
    jobject,
    jstring rankBadge,
    jstring rawName
) {
    const char* rank = rankBadge ? env->GetStringUTFChars(rankBadge, nullptr) : "";
    const char* name = rawName ? env->GetStringUTFChars(rawName, nullptr) : "";
    const std::string formatted = oneclient::NametagFormatter::format(rank, name);
    if (rankBadge) env->ReleaseStringUTFChars(rankBadge, rank);
    if (rawName) env->ReleaseStringUTFChars(rawName, name);
    return env->NewStringUTF(formatted.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeBuildServerJoinUri(
    JNIEnv* env,
    jobject,
    jstring serverName,
    jstring host,
    jint port
) {
    const char* sName = serverName ? env->GetStringUTFChars(serverName, nullptr) : "";
    const char* sHost = host ? env->GetStringUTFChars(host, nullptr) : "";
    const std::string uri = oneclient::BedrockLaunchRouter::serverJoinUri(sName, sHost, port);
    if (serverName) env->ReleaseStringUTFChars(serverName, sName);
    if (host) env->ReleaseStringUTFChars(host, sHost);
    return env->NewStringUTF(uri.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_data_OneConfigNative_nativeTriggerAutoGg(JNIEnv* env, jobject, jlong nowMs) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    const std::string msg = gAutoGg.trigger(static_cast<int64_t>(nowMs));
    return env->NewStringUTF(msg.c_str());
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeSetKeystroke(
    JNIEnv*,
    jobject,
    jint keyBit,
    jboolean pressed
) {
    std::lock_guard<std::mutex> lock(gFeatureMutex);
    gKeystrokes.setKey(static_cast<oneclient::KeystrokesState::KeyBit>(keyBit), pressed == JNI_TRUE);
    return static_cast<jint>(gKeystrokes.bitmask());
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_data_OneConfigNative_nativeSnapPillX(
    JNIEnv*,
    jobject,
    jint x,
    jint y,
    jint width,
    jint height,
    jint screenW,
    jint screenH,
    jint marginPx
) {
    return oneclient::EdgeSnapper::snapToEdge(x, y, width, height, screenW, screenH, marginPx).x;
}
