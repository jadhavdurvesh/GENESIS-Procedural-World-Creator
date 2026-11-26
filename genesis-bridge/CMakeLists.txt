cmake_minimum_required(VERSION 3.20)
project(genesis-bridge C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)

add_library(genesis_bridge STATIC
    src/bridge.c
)

target_include_directories(genesis_bridge PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/include
)
