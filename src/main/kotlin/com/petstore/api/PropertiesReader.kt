package com.petstore.api

import io.github.cdimascio.dotenv.Dotenv
import java.util.Properties

object EnvConfig {
    private val props = Properties()
    private val dotenv = Dotenv.load()

    private val env: String = System.getProperty("env") ?: "dev"

    init {
        val inputStream = javaClass.classLoader.getResourceAsStream("$env.petstore.properties")
            ?: throw IllegalArgumentException("Missing properties file for env: $env")
        props.load(inputStream)
    }

    val apiUrl: String get() = props.getProperty("api.url")

    // Dynamically resolve the correct API key placeholder
    val apiKey: String
        get() {
            val rawKey = props.getProperty("api.key") // e.g. ${STG_API_KEY}
            val regex = Regex("""\$\{(.+?)\}""")
            return regex.replace(rawKey) { matchResult ->
                val envVarName = matchResult.groupValues[1]
                dotenv[envVarName] ?: throw IllegalArgumentException("Missing env variable: $envVarName")
            }
        }
}
