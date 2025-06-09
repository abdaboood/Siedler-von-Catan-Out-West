package de.uniks.stp25.ws;

import org.fulib.fx.controller.Subscriber;

// diese Klasse ist nur für destroy Test
public class MockSubscriber extends Subscriber {
    private boolean disposed = false;

    @Override
    public void dispose() {
        disposed = true;
    }

    public boolean isDisposed() {
        return disposed;
    }
}

