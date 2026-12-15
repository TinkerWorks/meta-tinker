# Builds tinkersensors from ESPHome's generated sources (export-src.sh in
# tinkersensors/build) with the toolchain from the environment.
# flags.mk carries the build flags ESPHome chose for the config.
include flags.mk

NOISE ?= noise-c

CPPFLAGS += -Isrc -I$(NOISE)/include -I$(NOISE)/src \
	-DNOISE_USE_PROTOCOL_NAME_TABLE=0 -DNOISE_USE_FALLBACK=0 -DNOISE_USE_HFS=0 \
	-DTINKERSENSORS_NOISE_PSK='$(NOISE_PSK)'
CFLAGS += $(filter-out -std=%,$(ESPHOME_FLAGS))
CXXFLAGS += $(ESPHOME_FLAGS) $(ESPHOME_CXXFLAGS)
LDLIBS += -lsodium -lgpiod -lpthread

SRCS := $(shell find src $(NOISE)/src -name '*.cpp' -o -name '*.c')
OBJS := $(SRCS:%=obj/%.o)

tinkersensors: $(OBJS)
	$(CXX) $(LDFLAGS) -o $@ $^ $(LDLIBS)

obj/%.cpp.o: %.cpp
	@mkdir -p $(@D)
	$(CXX) $(CPPFLAGS) $(CXXFLAGS) -c -o $@ $<

obj/%.c.o: %.c
	@mkdir -p $(@D)
	$(CC) $(CPPFLAGS) $(CFLAGS) -c -o $@ $<

clean:
	rm -rf obj tinkersensors

.PHONY: clean
