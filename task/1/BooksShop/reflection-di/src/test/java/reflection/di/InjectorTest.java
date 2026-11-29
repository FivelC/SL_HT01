package reflection.di;

import junit.framework.TestCase;

public class InjectorTest extends TestCase {
    private interface Reader {}
    private interface Writer {}

    @Singleton
    private static class Service implements Reader, Writer {
        @Inject
        private Dependency dependency;
    }

    private static class Dependency {}

    private static class Parent {
        @Inject
        private Reader reader;
    }

    private static class Consumer extends Parent {
        @Inject
        private Writer writer;
    }

    private static class First {
        @Inject
        private Second second;
    }

    private static class Second {
        @Inject
        private First first;
    }

    public void testInjectsExistingObjectAndSharesImplementationAcrossInterfaces() {
        Injector injector = new Injector();
        Dependency dependency = new Dependency();
        injector.bindInstance(Dependency.class, dependency);
        injector.bind(Reader.class, Service.class);
        injector.bind(Writer.class, Service.class);

        Consumer consumer = new Consumer();
        injector.inject(consumer);

        assertSame(((Parent) consumer).reader, consumer.writer);
        assertSame(consumer.writer, injector.create(Service.class));
        assertSame(dependency, ((Service) consumer.writer).dependency);
    }

    public void testRejectsMissingInterfaceBinding() {
        try {
            new Injector().create(Reader.class);
            fail("Ожидалась ошибка отсутствующей реализации");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(Reader.class.getName()));
        }
    }

    public void testDetectsDependencyCycle() {
        try {
            new Injector().create(First.class);
            fail("Ожидалась ошибка циклической зависимости");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(First.class.getName()));
            assertTrue(e.getMessage().contains(Second.class.getName()));
        }
    }
}
