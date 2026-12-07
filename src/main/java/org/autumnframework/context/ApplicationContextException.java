package org.autumnframework.context;

import org.autumnframework.beans.BeansException;

public class ApplicationContextException extends BeansException {

    public ApplicationContextException(String message) {
        super(message);
    }

    public ApplicationContextException(String message, Throwable e) {
        super(message, e);
    }
}
