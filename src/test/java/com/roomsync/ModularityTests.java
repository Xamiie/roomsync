package com.roomsync;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    ApplicationModules modules = ApplicationModules.of(RoomSyncApplication.class);

    @Test
    void verifyModularity() {
        modules.verify();
    }
}
