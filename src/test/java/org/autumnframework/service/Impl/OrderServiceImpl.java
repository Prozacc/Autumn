package org.autumnframework.service.Impl;

import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.service.IdService;
import org.autumnframework.service.OrderService;
import org.autumnframework.stereotype.Component;
import org.autumnframework.stereotype.Inspect;

@Inspect
@Component
public class OrderServiceImpl implements OrderService {

    @Autowired
    public IdService idService;

    @Override
    public String order() {
        return "order-" + idService.next();
    }
}
