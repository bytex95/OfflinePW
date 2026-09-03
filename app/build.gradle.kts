plugins {
	id("com.android.application")
}

android {
	namespace = "co.bh.offlinepw"
	compileSdk = 36
	defaultConfig {
		applicationId = "co.bh.offlinepw"
		minSdk = 14
		targetSdk = 36
		versionCode = 18
		versionName = "4.0"
		multiDexEnabled = true
	}
	buildTypes {
		release {
			isMinifyEnabled = true
			isShrinkResources = true
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),"proguard-rules.pro")
			android.applicationVariants.all {
				val variant = this
				variant.outputs.all {
					val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
					output.outputFileName = "OfflinePW_${variant.versionName}.apk"
				}
			}
		}
		debug {
			applicationIdSuffix = ".sexy"
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_1_8
		targetCompatibility = JavaVersion.VERSION_1_8
	}
}

dependencies {
	implementation("androidx.appcompat:appcompat:1.6.1")
	implementation("androidx.constraintlayout:constraintlayout:2.1.4")
	implementation("com.google.android.material:material:1.11.0")
	implementation("androidx.multidex:multidex:2.0.1")
	implementation("org.bouncycastle:bcprov-jdk18on:1.84")
}