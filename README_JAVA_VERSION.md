# Java Version Fix

## Problem
The backend is failing with:
```
UnsupportedClassVersionError: class file version 68.0, this version of the Java Runtime only recognizes class file versions up to 67.0
```

This means:
- Code was compiled with **Java 24** (class file version 68.0)
- Runtime is **Java 23 or earlier** (only recognizes up to 67.0)
- Project requires **Java 21** (as specified in pom.xml)

## Solution

### Option 1: Clean and Rebuild (Recommended)

1. **Check your Java version:**
   ```bash
   java -version
   ```
   Should show Java 21 or compatible version.

2. **Set JAVA_HOME to Java 21** (if you have multiple Java versions):
   ```bash
   # Windows PowerShell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
   
   # Or set it permanently in System Environment Variables
   ```

3. **Clean Maven build:**
   ```bash
   cd backend
   mvn clean
   mvn compile
   mvn spring-boot:run
   ```

### Option 2: Use Maven Toolchains (If you have multiple Java versions)

Create `backend/.m2/toolchains.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides>
      <version>21</version>
    </provides>
    <configuration>
      <jdkHome>C:\Program Files\Java\jdk-21</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
```

### Option 3: Use Java 21 Explicitly

If you have Java 21 installed but Maven is using a different version:

```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%

# Then run
cd backend
mvn clean spring-boot:run
```

## Verify

After fixing, verify:
```bash
java -version  # Should show Java 21
mvn -version   # Should show Maven using Java 21
```

Then rebuild:
```bash
cd backend
mvn clean spring-boot:run
```
