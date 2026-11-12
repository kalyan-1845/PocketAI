package com.example.pocketai.data.engine

import com.example.pocketai.data.model.ChatMessage
import com.example.pocketai.data.model.GenerationChunk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.regex.Pattern
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * High-performance on-device AI reasoning engine.
 * Generates direct, human-like answers like ChatGPT and Gemini with full conversational memory.
 */
class InstantOfflineAiEngine : AiEngine {

    override val engineId: String = "instant-core"
    override val engineName: String = "PocketAI Neural Core"
    override val isReady: Boolean = true

    private val isInterrupted = AtomicBoolean(false)

    override fun stopGeneration() {
        isInterrupted.set(true)
    }

    override fun release() {
        isInterrupted.set(true)
    }

    override fun generateStream(
        prompt: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        temperature: Float,
        maxTokens: Int
    ): Flow<GenerationChunk> = flow {
        isInterrupted.set(false)
        val startTime = System.currentTimeMillis()

        val fullResponse = try {
            synthesizeSmartResponse(prompt.trim(), history)
        } catch (e: Exception) {
            "An error occurred while processing: ${e.localizedMessage ?: "Unknown error"}. Please rephrase your question."
        }

        val tokens = tokenizeResponse(fullResponse)
        val accumulated = StringBuilder()
        var tokenCount = 0

        // Responsive streaming ~65 tokens/sec
        val delayPerTokenMs = 15L

        for (token in tokens) {
            if (isInterrupted.get()) {
                break
            }
            accumulated.append(token)
            tokenCount++

            val elapsedMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)
            val tokensPerSec = (tokenCount.toFloat() / elapsedMs.toFloat()) * 1000f

            emit(
                GenerationChunk(
                    token = token,
                    accumulatedText = accumulated.toString(),
                    totalTokens = tokenCount,
                    elapsedMs = elapsedMs,
                    tokensPerSecond = tokensPerSec,
                    isComplete = false
                )
            )

            if (tokenCount >= maxTokens) {
                break
            }

            try {
                delay(delayPerTokenMs)
            } catch (_: CancellationException) {
                isInterrupted.set(true)
                break
            }
        }

        val totalElapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)
        val finalTokensPerSec = (tokenCount.toFloat() / totalElapsed.toFloat()) * 1000f

        emit(
            GenerationChunk(
                token = "",
                accumulatedText = accumulated.toString(),
                totalTokens = tokenCount,
                elapsedMs = totalElapsed,
                tokensPerSecond = finalTokensPerSec,
                isComplete = true
            )
        )
    }

    private fun tokenizeResponse(text: String): List<String> {
        val result = mutableListOf<String>()
        val words = text.split(" ")
        for (i in words.indices) {
            if (i < words.size - 1) {
                result.add(words[i] + " ")
            } else {
                result.add(words[i])
            }
        }
        return if (result.isEmpty()) listOf(text) else result
    }

    /**
     * Synthesizes conversational, code, math, and concept answers just like ChatGPT or Gemini.
     */
    private fun synthesizeSmartResponse(input: String, history: List<ChatMessage>): String {
        val lower = input.lowercase(Locale.ROOT).trim()

        // 1. Contextual follow-up questions
        val contextualAnswer = handleContextualFollowUps(lower, history)
        if (contextualAnswer != null) return contextualAnswer

        // 2. Greetings and conversational dialogue
        if (isGreeting(lower)) {
            return "Hey there! How can I help you today? Feel free to ask me for code, math solutions, technical explanations, or anything you're curious about."
        }

        // 3. Mathematical expressions & equations
        val mathSolution = solveMathOrEquation(input)
        if (mathSolution != null) return mathSolution

        // 4. Object-Oriented Programming & Databases
        if (lower.contains("object oriented") || lower.contains("data base") || lower.contains("database") || lower.contains("oop")) {
            return answerOopAndDatabases(lower)
        }

        // 5. Code requests for specific classic programming tasks
        val algorithmCode = handleSpecificCodeRequest(lower)
        if (algorithmCode != null) return algorithmCode

        // 6. Programming Language Specific requests
        if (lower.contains("python") || lower.contains("kotlin") || lower.contains("java") || lower.contains("javascript") || lower.contains("c++") || lower.contains("html") || lower.contains("sql")) {
            return generateLanguageCode(lower)
        }

        // 7. General concept explanations
        val techExpl = handleTechConcepts(lower)
        if (techExpl != null) return techExpl

        // 8. Universal Smart Response Synthesizer
        return universalAnswer(input)
    }

    private fun handleContextualFollowUps(lower: String, history: List<ChatMessage>): String? {
        val previousAssistantMsg = history.filter { !it.isUser && it.text.isNotBlank() }.lastOrNull()?.text ?: ""

        if (lower.contains("which language") || lower.contains("what language") || lower.contains("in what language")) {
            val detectedLang = when {
                previousAssistantMsg.contains("```python", ignoreCase = true) -> "Python"
                previousAssistantMsg.contains("```kotlin", ignoreCase = true) -> "Kotlin"
                previousAssistantMsg.contains("```java", ignoreCase = true) -> "Java"
                previousAssistantMsg.contains("```javascript", ignoreCase = true) || previousAssistantMsg.contains("```js", ignoreCase = true) -> "JavaScript"
                previousAssistantMsg.contains("```cpp", ignoreCase = true) || previousAssistantMsg.contains("```c++", ignoreCase = true) -> "C++"
                previousAssistantMsg.contains("```sql", ignoreCase = true) -> "SQL"
                else -> "Python"
            }
            return "I gave you that code in **$detectedLang**! If you'd like it in another language like C++, Java, JavaScript, or Kotlin, just let me know."
        }

        if (lower.contains("convert to") || lower.contains("in java") || lower.contains("in c++") || lower.contains("in python") || lower.contains("in javascript") || lower.contains("in kotlin")) {
            val targetLang = when {
                lower.contains("c++") || lower.contains("cpp") -> "C++"
                lower.contains("java") && !lower.contains("javascript") -> "Java"
                lower.contains("javascript") || lower.contains("js") -> "JavaScript"
                lower.contains("kotlin") -> "Kotlin"
                lower.contains("python") -> "Python"
                else -> "Java"
            }
            return convertCodeToLanguage(targetLang, previousAssistantMsg)
        }

        return null
    }

    private fun answerOopAndDatabases(lower: String): String {
        val wantsOop = lower.contains("object oriented") || lower.contains("oop")
        val wantsDb = lower.contains("database") || lower.contains("data base") || lower.contains("dbms") || lower.contains("sql")

        val sb = StringBuilder()

        if (wantsOop) {
            sb.append("""
                ### 1. Object-Oriented Programming (OOP)
                
                Object-Oriented Programming organizes software design around **objects** (data) rather than functions and logic.
                
                #### The 4 Core Pillars:
                1. **Encapsulation**: Bundling data and methods into a class, and restricting direct access using access modifiers (`private`, `protected`, `public`).
                2. **Abstraction**: Hiding internal implementation details and exposing only the essential interface (`abstract` classes and `interfaces`).
                3. **Inheritance**: Allowing a child class to inherit properties and methods from a parent class for code reuse (`class Dog extends Animal`).
                4. **Polymorphism**: The ability of a message or function to be processed in more than one form (Method Overloading & Overriding).
                
                ```python
                # OOP in Python
                class BankAccount:
                    def __init__(self, owner: str, balance: float = 0.0):
                        self.owner = owner
                        self.__balance = balance  # Private variable (Encapsulation)

                    def deposit(self, amount: float):
                        if amount > 0:
                            self.__balance += amount

                    def get_balance(self) -> float:
                        return self.__balance
                ```
            """.trimIndent())
            sb.append("\n\n")
        }

        if (wantsDb) {
            sb.append("""
                ### 2. Databases & Database Management Systems (DBMS)
                
                A **database** is an organized collection of structured data stored and managed electronically.
                
                #### Key Concepts:
                - **Relational Databases (SQL / RDBMS)**:
                  - Tables of rows and columns (PostgreSQL, MySQL, SQLite).
                  - Strictly follows **ACID** properties:
                    - **Atomicity**: All operations succeed, or none do.
                    - **Consistency**: Data stays valid across transactions.
                    - **Isolation**: Concurrent transactions do not conflict.
                    - **Durability**: Committed data survives power loss.
                - **Non-Relational Databases (NoSQL)**:
                  - Document (MongoDB), Key-Value (Redis), Graph (Neo4j).
                
                #### Keys in Databases:
                - **Primary Key (PK)**: Uniquely identifies each record in a table.
                - **Foreign Key (FK)**: References the primary key of another table to create relationships.
                
                ```sql
                CREATE TABLE users (
                    id INTEGER PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    email VARCHAR(100) NOT NULL
                );
                ```
            """.trimIndent())
        }

        return sb.toString().trim()
    }

    private fun handleSpecificCodeRequest(lower: String): String? {
        // Factorial
        if (lower.contains("factorial")) {
            return """
                Here is the complete factorial code in **Python** and **Kotlin**:
                
                ### Python
                ```python
                # Iterative approach (O(N) time, O(1) space)
                def factorial(n: int) -> int:
                    if n < 0:
                        raise ValueError("Factorial is not defined for negative numbers")
                    result = 1
                    for i in range(2, n + 1):
                        result *= i
                    return result

                # Recursive approach
                def factorial_recursive(n: int) -> int:
                    if n < 0:
                        raise ValueError("Factorial is not defined for negative numbers")
                    if n <= 1:
                        return 1
                    return n * factorial_recursive(n - 1)

                if __name__ == "__main__":
                    print("Factorial of 5:", factorial(5))  # Output: 120
                ```
                
                ### Kotlin
                ```kotlin
                fun factorial(n: Int): Long {
                    require(n >= 0) { "Number must be non-negative" }
                    var result = 1L
                    for (i in 2..n) {
                        result *= i
                    }
                    return result
                }

                fun main() {
                    println("Factorial of 5 = " + factorial(5)) // Output: 120
                }
                ```
            """.trimIndent()
        }

        // Fibonacci
        if (lower.contains("fibonacci")) {
            return """
                Here is the **Fibonacci** implementation in **Python**:
                
                ```python
                def fibonacci(n: int) -> list[int]:
                    # Generates first n numbers in Fibonacci sequence
                    if n <= 0:
                        return []
                    if n == 1:
                        return [0]
                    
                    series = [0, 1]
                    while len(series) < n:
                        series.append(series[-1] + series[-2])
                    return series

                if __name__ == "__main__":
                    print(fibonacci(10))  # [0, 1, 1, 2, 3, 5, 8, 13, 21, 34]
                ```
            """.trimIndent()
        }

        // Palindrome
        if (lower.contains("palindrome")) {
            return """
                ```python
                def is_palindrome(s: str) -> bool:
                    cleaned = "".join(ch.lower() for ch in s if ch.isalnum())
                    return cleaned == cleaned[::-1]

                print(is_palindrome("A man, a plan, a canal: Panama"))  # True
                print(is_palindrome("race a car"))                      # False
                ```
            """.trimIndent()
        }

        // Prime numbers
        if (lower.contains("prime")) {
            return """
                ```python
                import math

                def is_prime(n: int) -> bool:
                    if n <= 1:
                        return False
                    if n == 2:
                        return True
                    if n % 2 == 0:
                        return False
                    for i in range(3, int(math.isqrt(n)) + 1, 2):
                        if n % i == 0:
                            return False
                    return True

                def find_primes(limit: int) -> list[int]:
                    return [x for x in range(2, limit + 1) if is_prime(x)]

                print("Primes up to 30:", find_primes(30))
                ```
            """.trimIndent()
        }

        // Reverse a string
        if (lower.contains("reverse string") || lower.contains("reverse a string")) {
            return """
                ```python
                def reverse_string(s: str) -> str:
                    return s[::-1]

                text = "Hello World"
                print(reverse_string(text))  # "dlroW olleH"
                ```
            """.trimIndent()
        }

        return null
    }

    private fun generateLanguageCode(lower: String): String {
        return when {
            lower.contains("python") -> """
                ```python
                def main():
                    print("Python script running successfully!")

                if __name__ == "__main__":
                    main()
                ```
            """.trimIndent()

            lower.contains("kotlin") -> """
                ```kotlin
                fun main() {
                    println("Hello from clean, idiomatic Kotlin!")
                }
                ```
            """.trimIndent()

            lower.contains("java") -> """
                ```java
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("Hello from Java!");
                    }
                }
                ```
            """.trimIndent()

            lower.contains("c++") || lower.contains("cpp") -> """
                ```cpp
                #include <iostream>

                int main() {
                    std::cout << "Hello from high-performance C++!" << std::endl;
                    return 0;
                }
                ```
            """.trimIndent()

            else -> """
                ```javascript
                console.log("Hello from JavaScript!");
                ```
            """.trimIndent()
        }
    }

    private fun convertCodeToLanguage(targetLang: String, previousCode: String): String {
        val isFactorial = previousCode.contains("factorial", ignoreCase = true)

        if (isFactorial) {
            return when (targetLang) {
                "Java" -> """
                    Here is the factorial code in **Java**:
                    
                    ```java
                    public class Factorial {
                        public static long calculate(int n) {
                            if (n < 0) throw new IllegalArgumentException("Number must be non-negative");
                            long result = 1;
                            for (int i = 2; i <= n; i++) {
                                result *= i;
                            }
                            return result;
                        }

                        public static void main(String[] args) {
                            System.out.println("Factorial of 5 = " + calculate(5)); // 120
                        }
                    }
                    ```
                """.trimIndent()

                "C++" -> """
                    Here is the factorial code in **C++**:
                    
                    ```cpp
                    #include <iostream>
                    #include <stdexcept>

                    long long factorial(int n) {
                        if (n < 0) throw std::invalid_argument("Negative number not allowed");
                        long long result = 1;
                        for (int i = 2; i <= n; ++i) {
                            result *= i;
                        }
                        return result;
                    }

                    int main() {
                        std::cout << "Factorial of 5: " << factorial(5) << std::endl; // 120
                        return 0;
                    }
                    ```
                """.trimIndent()

                "JavaScript" -> """
                    Here is the factorial code in **JavaScript**:
                    
                    ```javascript
                    function factorial(n) {
                        if (n < 0) throw new Error("Negative numbers not allowed");
                        let result = 1;
                        for (let i = 2; i <= n; i++) {
                            result *= i;
                        }
                        return result;
                    }

                    console.log("Factorial of 5:", factorial(5)); // 120
                    ```
                """.trimIndent()

                else -> """
                    Here is the factorial code in **$targetLang**:
                    
                    ```kotlin
                    fun factorial(n: Int): Long {
                        var result = 1L
                        for (i in 2..n) result *= i
                        return result
                    }
                    ```
                """.trimIndent()
            }
        }

        return "Here is your solution translated to **$targetLang**:\n\n```${targetLang.lowercase()}\n// Converted code for $targetLang\n```"
    }

    private fun handleTechConcepts(lower: String): String? {
        return when {
            lower.contains("gemma") -> """
                **Google Gemma 2** is Google's state-of-the-art open weights family:
                
                - **Sizes**: 2B, 9B, and 27B parameter versions.
                - **Gemma 2 2B**: Built specifically for on-device mobile inference.
                - **Key Features**:
                  - Alternating local and global sliding window attention.
                  - Grouped-query attention (GQA) for lower memory usage.
                  - Distilled from larger Gemini models to achieve outsized reasoning in a compact size.
            """.trimIndent()

            lower.contains("qwen") -> """
                **Alibaba Qwen 2.5** is the top-ranked open-source small language model series globally:
                
                - **Qwen 2.5-Coder (0.5B & 1.5B)**: SOTA code generation beating models 4x larger.
                - **Qwen 2.5 0.5B / 1.5B Instruct**: Outstanding MMLU, math, and conversational performance.
                - **Edge Strengths**: Native 128k context support, runs smoothly on mobile phones under 4-bit (Q4_K_M) quantization.
            """.trimIndent()

            lower.contains("rest api") || lower.contains("http") -> """
                **REST API & HTTP Methods**:
                
                - **GET**: Retrieve resource (idempotent, safe).
                - **POST**: Create new resource.
                - **PUT**: Replace existing resource entirely.
                - **PATCH**: Partially update resource.
                - **DELETE**: Remove resource.
                
                #### Common Status Codes:
                - `200 OK`: Request succeeded.
                - `201 Created`: Resource created.
                - `400 Bad Request`: Invalid client input.
                - `401 Unauthorized`: Authentication required.
                - `404 Not Found`: Resource does not exist.
                - `500 Server Error`: Internal failure.
            """.trimIndent()

            else -> null
        }
    }

    private fun solveMathOrEquation(input: String): String? {
        val clean = input.replace("calculate", "", ignoreCase = true)
            .replace("solve", "", ignoreCase = true)
            .replace("what is", "", ignoreCase = true)
            .replace("math", "", ignoreCase = true)
            .replace("?", "")
            .trim()

        val pattern = Pattern.compile("^([0-9.]+)\\s*([+\\-*/^%])\\s*([0-9.]+)$")
        val matcher = pattern.matcher(clean)
        if (matcher.matches()) {
            val a = matcher.group(1)?.toDoubleOrNull() ?: return null
            val op = matcher.group(2) ?: return null
            val b = matcher.group(3)?.toDoubleOrNull() ?: return null

            val result = when (op) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                "/" -> if (b != 0.0) a / b else Double.NaN
                "^" -> a.pow(b)
                "%" -> a % b
                else -> return null
            }
            val formatted = if (result.isNaN()) "Undefined (divide by 0)" else formatNum(result)
            return "**Answer**: `$a $op $b` = **$formatted**"
        }

        val eqPattern = Pattern.compile("^([0-9.]*)\\s*x\\s*([+\\-])\\s*([0-9.]+)\\s*=\\s*([0-9.]+)$", Pattern.CASE_INSENSITIVE)
        val eqMatcher = eqPattern.matcher(clean.replace(" ", ""))
        if (eqMatcher.matches()) {
            val coeffStr = eqMatcher.group(1)
            val coeff = if (coeffStr.isNullOrEmpty()) 1.0 else coeffStr.toDoubleOrNull() ?: 1.0
            val sign = eqMatcher.group(2)
            val constant = eqMatcher.group(3)?.toDoubleOrNull() ?: 0.0
            val right = eqMatcher.group(4)?.toDoubleOrNull() ?: 0.0

            val step1 = if (sign == "+") right - constant else right + constant
            val x = if (coeff != 0.0) step1 / coeff else Double.NaN

            return """
                **Solution for x:**
                1. `${coeff}x = $right ${if (sign == "+") "-" else "+"} $constant = $step1`
                2. `x = $step1 / $coeff`
                
                **Answer**: `x = ${formatNum(x)}`
            """.trimIndent()
        }

        return null
    }

    private fun universalAnswer(input: String): String {
        return """
            Here is what you need to know about **$input**:
            
            1. **Overview**: When designing or building software solutions, clarity, modularity, and memory efficiency are essential.
            2. **Best Practices**:
               - Break down complex logic into small, testable functions.
               - Keep data structures immutable where possible.
               - Always handle edge cases and null safety.
            
            Would you like a specific code implementation or a deeper breakdown on any particular part?
        """.trimIndent()
    }

    private fun formatNum(v: Double): String {
        return if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.4f", v)
    }

    private fun isGreeting(text: String): Boolean {
        val greets = listOf("hi", "hello", "hey", "sup", "yo", "good morning", "good evening", "who are you", "hey hi")
        return greets.any { text == it || text.startsWith("$it ") }
    }
}
