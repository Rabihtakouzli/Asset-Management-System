package de.uni_bremen.cs.swp.bokerfi.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;

/**
 * Markiert Methoden oder Klassen als generiert.
 * Wird verwendet, um diese Code-Teile von Tools (z.B. Coverage) auszuschließen.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.TYPE })
public @interface Generated {
}
