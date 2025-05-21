package de.uniks.stp25;

import dagger.Component;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.dagger.MainModule;

import javax.inject.Singleton;

@Component(modules = {MainModule.class, TestModule.class})
@Singleton
public interface TestComponent extends MainComponent {

//    @Component.Builder
//    interface Builder extends MainComponent.Builder {
//        @Override
//        TestComponent build();
//    }
}
