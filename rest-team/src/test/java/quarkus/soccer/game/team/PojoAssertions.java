package quarkus.soccer.game.team;

import com.openpojo.reflection.PojoClass;
import com.openpojo.reflection.impl.PojoClassFactory;
import com.openpojo.validation.Validator;
import com.openpojo.validation.ValidatorBuilder;
import com.openpojo.validation.test.impl.GetterTester;
import com.openpojo.validation.test.impl.SetterTester;

/**
 * Replacement for pojo-tester (not compatible with JDK 12+): checks that getters and/or setters read and write the
 * backing field.
 */
public final class PojoAssertions {

    private PojoAssertions() {
    }

    public static void assertGettersWellImplemented(Class<?> clazz) {
        validate(clazz, ValidatorBuilder.create().with(new GetterTester()).build());
    }

    public static void assertSettersWellImplemented(Class<?> clazz) {
        validate(clazz, ValidatorBuilder.create().with(new SetterTester()).build());
    }

    private static void validate(Class<?> clazz, Validator validator) {
        PojoClass pojoClass = PojoClassFactory.getPojoClass(clazz);
        validator.validate(pojoClass);
    }
}
