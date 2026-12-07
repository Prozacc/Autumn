package org.autumnframework.service.Impl;

import org.autumnframework.service.IdService;
import org.autumnframework.stereotype.Component;
import org.autumnframework.stereotype.Inspect;

@Inspect
@Component
public class IdServiceImpl implements IdService {

    @Override
    public String next() {
        return "1";
    }
}
