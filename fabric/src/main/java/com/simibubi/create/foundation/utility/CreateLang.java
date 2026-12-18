package com.simibubi.create.foundation.utility;

/**
 * Compatibility shim for the 6.0.10.4 name of the fork's {@link Lang}.
 * In this Fabric port the language helpers still live in this package; the newer
 * shared sources import them through CreateLang. Static helpers are inherited.
 */
public class CreateLang extends Lang {
}
