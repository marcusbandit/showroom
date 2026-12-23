# ML Kit finds its parts by reflection. Its own rule keeps their classes but not the constructors
# reflection calls, and R8 no longer keeps those by itself.
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
