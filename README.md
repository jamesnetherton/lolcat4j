# lolcat4j

![Lolcat4j CI Build](https://github.com/jamesnetherton/lolcat4j/workflows/Lolcat4j%20CI%20Build/badge.svg?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.jamesnetherton/lolcat4j.svg?maxAge=600)](http://search.maven.org/#search%7Cga%7C1%7Clolcat4j)
[![license](https://img.shields.io/github/license/mashape/apistatus.svg?maxAge=600)](https://opensource.org/licenses/MIT)

Java port of the [lolcat Ruby Gem](https://github.com/busyloop/lolcat).

Requires Java 17 or later.

## Building with Maven

Clone this repository and run:

```bash
mvn clean package
```

## Running

First download the runnable JAR from the [latest release](https://github.com/jamesnetherton/lolcat4j/releases), then run as follows.

```bash
java -jar lolcat4j-0.5.0.jar [OPTION...] [FILE]...
```

Or download the native binary for your platform.

```bash
./lolcat4j-0.5.0-linux-amd64 [OPTION...] [FILE]...
```

Use `-` as a file name to read standard input, and `--` before file names which start with `-`.

When output is piped or redirected, input is copied unchanged unless `-f` is given (on Windows it is always colored).

## Use in your application

Add the following Maven dependency to your pom.xml:

```xml
<dependency>
  <groupId>com.github.jamesnetherton</groupId>
  <artifactId>lolcat4j</artifactId>
  <version>0.5.0</version>
</dependency>
```

Then use the builder class. To color some text:

```java
Lol lol = Lol.builder()
    .seed(1)
    .frequency(0.3)
    .spread(3.0)
    .text("Hello World!")
    .build();
lol.cat();
```

To color files or an `InputStream`, leave out `text`, which otherwise takes precedence:

```java
Lol lol = Lol.builder()
    .inputStream(myInputStream)
    .file(new File("my-file.txt"))
    .build();
lol.cat();
```

For animation, add a call to `animate()`:

```java
Lol lol = Lol.builder()
    .animate()
    .text("Hello World!")
    .build();
lol.cat();
```

To use all of the default values and read standard input:

```java
Lol lol = Lol.builder().build();
lol.cat();
```

To write somewhere other than standard output, set a `PrintStream`. Color detection still follows the terminal, so add `force()` if the codes are always wanted:

```java
Lol lol = Lol.builder()
    .output(System.err)
    .force()
    .text("Hello World!")
    .build();
lol.cat();
```

To get the colored text as a `String`:

```java
String rainbow = Lol.builder().build().colorize("Hello World!");
```

These two require version 0.6.0 or later.

## Logback

From version 0.6.0, parts of a log pattern can be colored. You need Logback on your classpath, as lolcat4j does not bring it in. Logback versions before 1.5.13 use `converterClass` instead of `class`.

```xml
<configuration>
  <conversionRule conversionWord="rainbow"
      class="com.github.jamesnetherton.lolcat4j.logback.RainbowConverter"/>

  <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
      <pattern>%-5level %rainbow(%msg){}%n</pattern>
    </encoder>
  </appender>

  <root level="info">
    <appender-ref ref="CONSOLE"/>
  </root>
</configuration>
```

Keep the empty `{}`: without it, Logback 1.5.38 writes `%n` as literal text instead of starting a new line.

Color codes are always written, so use it only on appenders which go to a terminal.

## java.util.logging and JBoss LogManager

From version 0.6.0, `RainbowFormatter` colors log messages from `java.util.logging`, and from anything built on it, such as
JBoss LogManager. It needs no other dependencies. For example, in `logging.properties`:

```properties
handlers=java.util.logging.ConsoleHandler
java.util.logging.ConsoleHandler.formatter=com.github.jamesnetherton.lolcat4j.jul.RainbowFormatter
```

Then run your application with `-Djava.util.logging.config.file=logging.properties`. Color codes are always written, so use
it only on handlers which go to a terminal.

## Options

| Option         | Description              | Type    | Default Value |
|----------------|--------------------------|---------|---------------|
| -A, --angle    | Stripe angle in degrees: 0 is horizontal, 90 is vertical | Double | about 34 |
| -a, --animate  | Enable psychedelics      | Boolean | false         |
| -b, --block    | Animate all of the input at once | Boolean | false |
| -d, --duration | Animation duration       | Integer | 12            |
| -F, --freq     | Rainbow frequency        | Double  | 0.1           |
| -f, --force    | Force color when output is not a terminal | Boolean | false |
| -h, --help     | Show usage message       |         |               |
| -i, --invert   | Invert fg and bg         | Boolean | false         |
| -S, --seed     | Rainbow seed, 0 = random | Integer | 0             |
| -s, --speed    | Animation speed          | Double  | 20.0          |
| -P, --palette  | `rainbow`, `pastel`, `neon` or `fire` | String | rainbow |
| -p, --spread   | Rainbow spread           | Double  | 3.0           |
| -t, --truecolor | 24-bit color, automatic if `COLORTERM` asks for it | Boolean | false |
| -v, --version  | Print version and exit   |         |               |

## Extras

These go beyond the Ruby gem, and are all off by default. They require version 0.6.0 or later.

```bash
java -jar lolcat4j.jar --palette fire README.md
java -jar lolcat4j.jar --angle 90 README.md
java -jar lolcat4j.jar --block -d 40 banner.txt
```

`--block` waits for the end of the input before drawing, so do not use it on a live stream. Where the input is taller than
the terminal, earlier lines are printed straight away and only the last screenful is animated.

In the library, these are `palette(Palette.FIRE)`, `angle(90.0)` and `block()`.
