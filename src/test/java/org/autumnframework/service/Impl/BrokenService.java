package org.autumnframework.service.Impl;

import org.autumnframework.stereotype.Component;

@Component
public class BrokenService {

    public BrokenService() {
        throw new IllegalStateException("构造器故障注入");
    }
}
