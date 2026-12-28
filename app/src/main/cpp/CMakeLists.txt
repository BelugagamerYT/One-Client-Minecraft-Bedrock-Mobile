cmake_minimum_required(VERSION 3.22.1)
project("oneconfig" LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(
    oneconfig
    SHARED
    oneconfig_engine.cpp
    oneclient_features.cpp
    oneconfig_jni.cpp
    oneclient_jni.cpp
)

target_include_directories(oneconfig PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

find_library(log-lib log)
target_link_libraries(oneconfig ${log-lib})
