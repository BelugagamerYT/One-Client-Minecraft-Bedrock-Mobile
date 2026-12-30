cmake_minimum_required(VERSION 3.22)
project(oneclient_bedrock_native LANGUAGES CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "ONE CLIENT native mod must be built with the Android NDK.")
endif()
if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "Only arm64-v8a is currently supported.")
endif()

include(FetchContent)
FetchContent_Declare(
    preloader_android
    GIT_REPOSITORY https://github.com/LiteLDev/preloader-android.git
    GIT_TAG 0.2.2
)
FetchContent_MakeAvailable(preloader_android)

add_library(oneclient_native SHARED
    src/OneClientMod.cpp
)
target_compile_features(oneclient_native PRIVATE cxx_std_20)
target_include_directories(oneclient_native PRIVATE
    "${preloader_android_SOURCE_DIR}/include"
)
target_link_libraries(oneclient_native PRIVATE preloader)
find_library(android_log log)
if(android_log)
    target_link_libraries(oneclient_native PRIVATE "${android_log}")
endif()
set_target_properties(oneclient_native PROPERTIES
    OUTPUT_NAME "oneclient_native"
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN YES
)
