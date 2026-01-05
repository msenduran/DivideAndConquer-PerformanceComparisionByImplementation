cmake_minimum_required(VERSION 3.10)
project(CPP_MergeSort VERSION 1.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(Threads REQUIRED)

include_directories(${CMAKE_SOURCE_DIR}/include)

set(SRCS
	src/benchmark_main.cpp
	src/mergesort_common.cpp
	src/mergesort_sequential.cpp
	src/mergesort_threaded.cpp
	src/mergesort_async.cpp
)

add_executable(bench ${SRCS})
target_include_directories(bench PRIVATE ${CMAKE_SOURCE_DIR}/include)
target_compile_features(bench PRIVATE cxx_std_20)
target_compile_options(bench PRIVATE -Wall -Wextra)
target_link_libraries(bench PRIVATE Threads::Threads)