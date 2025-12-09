# GraalVM

Um ein native Image mit GraalVM und Gradle zu erstellen, sind folgende Vorbereitungen notwendig:

- Visual Studio 2022 (mind. 17.6.0) und Microsoft Visual C++ (MSVC) installieren,
  siehe https://visualstudio.microsoft.com/de/downloads und https://www.graalvm.org/latest/getting-started/windows
- In `C:\Program Files (x86)\Microsoft Visual Studio\Installer` ggf. `setup.exe` aufrufen, um z.B.
  _Visual Studio Community_ zu aktualisieren
- GraalVM von https://www.graalvm.org/downloads muss als JDK in JAVA_HOME installiert sein.
  Dazu muss man IntelliJ IDEA beenden und den Gradle-Daemon mit `gradle --stop` beenden.
- In `build.gradle.kts` muss man beim Plugin `alias(libs.plugins.graalvm)` den Kommentar entfernen
- in `gradle.properties` muss man im Abschnitt für Spring bei der Property `nativeImage` den Kommentar entfernen
  und den Wert auf `true` setzen, damit
  - Umgebungsvariable wie z.B. `BP_NATIVE_IMAGE` gesetzt werden und
  - _Flyway_ deaktiviert wird

Jetzt kann man in einer _Eingabeaufforderung_ (**NICHT**: PowerShell) das Native Image
erstellen, was bei 64 GB RAM und 16 Prozessoren über 5 Minuten dauert:

```cmd
    "C:\Program Files\Microsoft Visual Studio\2022\Community\VC\Auxiliary\Build\vcvars64.bat"
    PATH
    .\gradlew nativeCompile
```

Das Native Image wird dann folgendermaßen in einer PowerShell oder in einer Eingabeaufforderung aufgerufen:

```PowerShell
    # siehe "application.yml" beim Profile "native"
    cp src\main\resources\certificate.crt build\native\nativeCompile
    cp src\main\resources\private-key.pem build\native\nativeCompile
    cd build\native\nativeCompile
    .\kunde.exe --spring.profiles.active=dev,native
```
