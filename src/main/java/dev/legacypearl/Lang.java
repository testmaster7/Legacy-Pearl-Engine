package dev.legacypearl;
final class Lang {
  static String tr(String s) {
    String key = "legacy_pearl_engine.ui." + Integer.toHexString(s.hashCode());
    return net.minecraft.client.resource.language.I18n.translate(key);
  }
}
