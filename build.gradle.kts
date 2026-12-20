plugins {
	id("net.fabricmc.fabric-loom") version "1.20.1"
}

val modId = property("mod.id") as String
val requiredJava = JavaVersion.VERSION_25
version = "${property("mod.version")}+mc${property("deps.minecraft")}"
base.archivesName = modId

repositories {
	exclusiveContent {
		forRepository { maven { name = "Modrinth"; url = uri("https://api.modrinth.com/maven") } }
		filter { includeGroup("maven.modrinth") }
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${property("deps.minecraft")}")
	implementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")

	// Optional integrations, compiled against only. The companion never ships their code.
	compileOnly(files(property("stellarity_jar") as String))
	compileOnly(files("libs/emi-api-compile.jar"))
}

loom {
	splitEnvironmentSourceSets()

	mods {
		create(modId) {
			sourceSet(sourceSets["main"])
			sourceSet(sourceSets["client"])
		}
	}

	fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
}

tasks.withType<ProcessResources> {
	inputs.property("version", project.property("mod.version"))
	inputs.property("minecraft", project.property("deps.minecraft"))
	inputs.property("fabric_api", project.property("deps.fabric_api"))

	val props = mapOf(
		"id" to project.property("mod.id"),
		"name" to project.property("mod.name"),
		"version" to project.property("mod.version"),
		"minecraft" to project.property("deps.minecraft"),
		"fabric_api" to project.property("deps.fabric_api")
	)
	filesMatching("fabric.mod.json") { expand(props) }
}

java {
	withSourcesJar()
	sourceCompatibility = requiredJava
	targetCompatibility = requiredJava
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

tasks.withType<Jar>().configureEach {
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.withType<ProcessResources>().configureEach {
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
