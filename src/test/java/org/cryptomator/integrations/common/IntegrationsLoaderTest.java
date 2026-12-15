package org.cryptomator.integrations.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.stream.Stream;

public class IntegrationsLoaderTest {

	@Nested
	@DisplayName("@CheckAvailability on static methods")
	public class StaticAvailabilityChecks {

		@CheckAvailability
		private static class StaticTrue {
			@CheckAvailability
			public static boolean test() {
				return true;
			}
		}

		@CheckAvailability
		private static class StaticFalse {
			@CheckAvailability
			public static boolean test() {
				return false;
			}
		}

		@Test
		@DisplayName("no @CheckAvailability will always pass")
		public void testPassesAvailabilityCheck0() {
			// @formatter:off
			class C1 {}
			@CheckAvailability class C2 {}
			class C3 {
				@CheckAvailability public static boolean test() { return false; }
			}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(C1.class));
			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(C2.class));
			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(C3.class));
		}

		@Test
		@DisplayName("@CheckAvailability on non-conforming methods will be skipped")
		public void testPassesAvailabilityCheck1() {
			// @formatter:off
			@CheckAvailability class C1 {
				@CheckAvailability private static boolean test1() { return false; }
				@CheckAvailability public static boolean test2(String foo) { return false; }
				@CheckAvailability public static String test3() { return "false"; }
			}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(C1.class));
		}

		@Test
		@DisplayName("@CheckAvailability on static method")
		public void testPassesAvailabilityCheck2() {
			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(StaticTrue.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(StaticFalse.class));
		}

		@Test
		@DisplayName("@CheckAvailability on inherited static method")
		public void testPassesAvailabilityCheck3() {
			// @formatter:off
			class C1 extends StaticTrue {}
			class C2 extends StaticFalse {}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesStaticAvailabilityCheck(C1.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(C2.class));
		}

		@Test
		@DisplayName("multiple @CheckAvailability methods")
		public void testPassesAvailabilityCheck4() {
			// @formatter:off
			class C1 extends StaticTrue {
				@CheckAvailability public static boolean test1() { return false; }
			}
			class C2 extends StaticFalse {
				@CheckAvailability public static boolean test1() { return true; }
			}
			@CheckAvailability class C3 {
				@CheckAvailability public static boolean test1() { return true; }
				@CheckAvailability public static boolean test2() { return false; }
			}
			// @formatter:on

			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(C1.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(C2.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(C3.class));
		}

		@Test
		@DisplayName("throwing @CheckAvailability methods are treated as false")
		public void testPassesAvailabilityCheckThrowing() {

			@CheckAvailability class C1 {
				@CheckAvailability public static boolean test() { throw new RuntimeException("FAIL"); }
			}

			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(C1.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(InitExceptionTestClass.class));
			Assertions.assertFalse(IntegrationsLoader.passesStaticAvailabilityCheck(InitExceptionTestClass.class)); //NoClassDefFoundError due to repated call
		}

	}

	@Nested
	@DisplayName("@CheckAvailability on instance methods")
	public class InstanceAvailabilityChecks {

		@CheckAvailability
		private static class InstanceTrue {
			@CheckAvailability
			public boolean test() {
				return true;
			}
		}

		@CheckAvailability
		private static class InstanceFalse {
			@CheckAvailability
			public boolean test() {
				return false;
			}
		}

		@Test
		@DisplayName("no @CheckAvailability will always pass")
		public void testPassesAvailabilityCheck0() {
			// @formatter:off
			class C1 {}
			@CheckAvailability class C2 {}
			class C3 {
				@CheckAvailability public boolean test() { return false; }
			}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(new C1()));
			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(new C2()));
			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(new C3()));
		}

		@Test
		@DisplayName("@CheckAvailability on non-conforming instance methods will be skipped")
		public void testPassesAvailabilityCheck1() {
			// @formatter:off
			@CheckAvailability class C1 {
				@CheckAvailability private boolean test1() { return false; }
				@CheckAvailability public boolean test2(String foo) { return false; }
				@CheckAvailability public String test3() { return "false"; }
			}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(C1.class));
		}

		@Test
		@DisplayName("@CheckAvailability on instance method")
		public void testPassesAvailabilityCheck2() {
			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(new InstanceTrue()));
			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new InstanceFalse()));
		}

		@Test
		@DisplayName("@CheckAvailability on inherited instance method")
		public void testPassesAvailabilityCheck3() {
			// @formatter:off
			class C1 extends InstanceTrue {}
			class C2 extends InstanceFalse {}
			// @formatter:on

			Assertions.assertTrue(IntegrationsLoader.passesInstanceAvailabilityCheck(new C1()));
			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C2()));
		}

		@Test
		@DisplayName("multiple @CheckAvailability methods")
		public void testPassesAvailabilityCheck4() {
			// @formatter:off
			class C1 extends InstanceTrue {
				@CheckAvailability public boolean test1() { return false; }
			}
			class C2 extends InstanceFalse {
				@CheckAvailability public boolean test1() { return true; }
			}
			@CheckAvailability class C3 {
				@CheckAvailability public boolean test1() { return true; }
				@CheckAvailability public boolean test2() { return false; }
			}
			// @formatter:on

			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C1()));
			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C2()));
			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C3()));
		}


		@Test
		@DisplayName("throwing @CheckAvailability methods are treated as false")
		public void testPassesAvailabilityCheckThrowing() {

			@CheckAvailability
			class C1 {
				@CheckAvailability public boolean test1() { throw new RuntimeException("FAIL"); }
			}

			@CheckAvailability
			class C2 {
				@CheckAvailability public boolean test1() { return true; }
				@CheckAvailability public boolean test2() { throw new RuntimeException("FAIL"); }
			}

			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C1()));
			Assertions.assertFalse(IntegrationsLoader.passesInstanceAvailabilityCheck(new C2()));
		}

	}

	@Nested
	@DisplayName("loadSpecific(...)")
	public class LoadSpecific {

		// @formatter:off
		private static class Available {}

		private static class OtherAvailable {}

		@CheckAvailability
		private static class StaticallyUnavailable {
			@CheckAvailability public static boolean test() { return false; }
		}

		@CheckAvailability
		private static class InstanceUnavailable {
			@CheckAvailability public boolean test() { return false; }
		}

		@OperatingSystem(OperatingSystem.Value.UNKNOWN)
		private static class UnsupportedOperatingSystem {}
		// @formatter:on

		@SuppressWarnings("unchecked")
		private static ServiceLoader.Provider<Object> provider(Object instance) {
			ServiceLoader.Provider<Object> provider = Mockito.mock(ServiceLoader.Provider.class);
			Mockito.doReturn(instance.getClass()).when(provider).type();
			Mockito.doReturn(instance).when(provider).get();
			return provider;
		}

		@Test
		@DisplayName("returns the provider with the given class name")
		public void testLoadByName() {
			var other = provider(new OtherAvailable());
			var instance = new Available();

			var result = IntegrationsLoader.loadSpecific(Stream.of(other, provider(instance)), Available.class.getName());

			Assertions.assertSame(instance, result.orElseThrow());
			Mockito.verify(other, Mockito.never()).get();
		}

		@Test
		@DisplayName("unknown class name yields empty result")
		public void testLoadUnknown() {
			var result = IntegrationsLoader.loadSpecific(Stream.of(provider(new Available())), "com.example.Unknown");

			Assertions.assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("provider failing its static availability check is not instantiated")
		public void testLoadStaticallyUnavailable() {
			var provider = provider(new StaticallyUnavailable());

			var result = IntegrationsLoader.loadSpecific(Stream.of(provider), StaticallyUnavailable.class.getName());

			Assertions.assertTrue(result.isEmpty());
			Mockito.verify(provider, Mockito.never()).get();
		}

		@Test
		@DisplayName("provider failing its instance availability check yields empty result")
		public void testLoadInstanceUnavailable() {
			var result = IntegrationsLoader.loadSpecific(Stream.of(provider(new InstanceUnavailable())), InstanceUnavailable.class.getName());

			Assertions.assertTrue(result.isEmpty());
		}

		@Test
		@DisplayName("provider for a different operating system is not instantiated")
		public void testLoadUnsupportedOperatingSystem() {
			var provider = provider(new UnsupportedOperatingSystem());

			var result = IntegrationsLoader.loadSpecific(Stream.of(provider), UnsupportedOperatingSystem.class.getName());

			Assertions.assertTrue(result.isEmpty());
			Mockito.verify(provider, Mockito.never()).get();
		}

		@Test
		@DisplayName("provider failing to instantiate yields empty result")
		public void testLoadFailingInstantiation() {
			var provider = provider(new Available());
			Mockito.doThrow(new ServiceConfigurationError("FAIL")).when(provider).get();

			var result = IntegrationsLoader.loadSpecific(Stream.of(provider), Available.class.getName());

			Assertions.assertTrue(result.isEmpty());
		}

	}

}