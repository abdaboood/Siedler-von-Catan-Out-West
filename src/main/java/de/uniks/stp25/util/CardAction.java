package de.uniks.stp25.util;

import io.reactivex.rxjava3.subjects.PublishSubject;

public interface CardAction {
    public final PublishSubject<String> moveErrorObserver = PublishSubject.create();
    public PublishSubject<String> getErrorObserver();
    public void execute();
}
