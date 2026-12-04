cmake_minimum_required(VERSION 3.22.1)
project("droidutl_core")

add_library(droidutl_core SHARED
    droidutl_core.cpp)

target_compile_features(droidutl_core PRIVATE cxx_std_17)
target_compile_options(droidutl_core PRIVATE -O2 -Wall -Wextra)
