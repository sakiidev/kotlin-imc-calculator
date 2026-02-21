import java.util.Scanner

data class Pessoa(
    val nome: String,
    val idade: Int,
    val peso: Double,
    val altura: Double
) {
    fun calcularIMC(): Double {
        return peso / (altura * altura)
    }
    
    fun classificarIMC(): String {
        val imc = calcularIMC()
        return when {
            imc < 18.5 -> "Abaixo do peso"
            imc < 25.0 -> "Peso normal"
            imc < 30.0 -> "Sobrepeso"
            imc < 35.0 -> "Obesidade Grau I"
            imc < 40.0 -> "Obesidade Grau II"
            else -> "Obesidade Grau III"
        }
    }
    
    fun pesoIdeal(): String {
        val imc = calcularIMC()
        val pesoIdealMin = 18.5 * (altura * altura)
        val pesoIdealMax = 24.9 * (altura * altura)
        
        return if (imc < 18.5) {
            "Você precisa ganhar ${"%.1f".format(pesoIdealMin - peso)} kg"
        } else if (imc > 24.9) {
            "Você precisa perder ${"%.1f".format(peso - pesoIdealMax)} kg"
        } else {
            "Você está no peso ideal!"
        }
    }
}

class CalculadoraIMC {
    private val scanner = Scanner(System.`in`)
    private val pessoas = mutableListOf<Pessoa>()
    
    fun limparTela() {
        repeat(50) { println() }
    }
    
    fun mostrarMenu() {
        println("\n" + "═".repeat(50))
        println("           CALCULADORA DE IMC")
        println("═".repeat(50))
        println("1. 📝 Calcular IMC")
        println("2. 📊 Ver histórico")
        println("3. 📈 Estatísticas")
        println("4. 🏆 Comparar IMCs")
        println("5. 📤 Exportar dados")
        println("6. 🚪 Sair")
        println("═".repeat(50))
    }
    
    fun calcularIMC() {
        println("\n📝 CALCULAR IMC")
        println("-".repeat(30))
        
        print("Nome: ")
        val nome = scanner.nextLine()
        
        print("Idade: ")
        val idade = scanner.nextInt()
        scanner.nextLine()
        
        print("Peso (kg): ")
        val peso = scanner.nextDouble()
        scanner.nextLine()
        
        print("Altura (m): ")
        val altura = scanner.nextDouble()
        scanner.nextLine()
        
        val pessoa = Pessoa(nome, idade, peso, altura)
        pessoas.add(pessoa)
        
        val imc = pessoa.calcularIMC()
        val classificacao = pessoa.classificarIMC()
        
        println("\n📊 RESULTADOS")
        println("-".repeat(30))
        println("Nome: ${pessoa.nome}")
        println("Idade: ${pessoa.idade} anos")
        println("Peso: ${pessoa.peso} kg")
        println("Altura: ${pessoa.altura} m")
        println("IMC: ${"%.2f".format(imc)}")
        println("Classificação: $classificacao")
        println("Recomendação: ${pessoa.pesoIdeal()}")
        
        // Tabela de referência
        println("\n📋 TABELA DE REFERÊNCIA")
        println("-".repeat(30))
        println("Abaixo do peso: < 18.5")
        println("Peso normal: 18.5 - 24.9")
        println("Sobrepeso: 25.0 - 29.9")
        println("Obesidade I: 30.0 - 34.9")
        println("Obesidade II: 35.0 - 39.9")
        println("Obesidade III: ≥ 40.0")
    }
    
    fun mostrarHistorico() {
        if (pessoas.isEmpty()) {
            println("\n📭 Nenhum cálculo realizado ainda.")
            return
        }
        
        println("\n📊 HISTÓRICO DE CÁLCULOS")
        println("-".repeat(50))
        println(String.format("%-20s %-10s %-10s %-10s %-15s", "Nome", "Peso", "Altura", "IMC", "Classificação"))
        println("-".repeat(50))
        
        pessoas.forEach { pessoa ->
            val imc = pessoa.calcularIMC()
            println(String.format("%-20s %-10.1f %-10.2f %-10.2f %-15s",
                pessoa.nome.take(20),
                pessoa.peso,
                pessoa.altura,
                imc,
                pessoa.classificarIMC()
            ))
        }
        println("-".repeat(50))
        println("Total de registros: ${pessoas.size}")
    }
    
    fun mostrarEstatisticas() {
        if (pessoas.isEmpty()) {
            println("\n📭 Nenhum dado para estatísticas.")
            return
        }
        
        val imcs = pessoas.map { it.calcularIMC() }
        val media = imcs.average()
        val maximo = imcs.maxOrNull() ?: 0.0
        val minimo = imcs.minOrNull() ?: 0.0
        
        println("\n📈 ESTATÍSTICAS GERAIS")
        println("-".repeat(30))
        println("Total de pessoas: ${pessoas.size}")
        println("Média de IMC: ${"%.2f".format(media)}")
        println("Maior IMC: ${"%.2f".format(maximo)}")
        println("Menor IMC: ${"%.2f".format(minimo)}")
        
        // Distribuição por classificação
        println("\n📊 DISTRIBUIÇÃO POR CLASSIFICAÇÃO")
        println("-".repeat(30))
        val classificacoes = pessoas.groupBy { it.classificarIMC() }
        classificacoes.forEach { (classificacao, lista) ->
            println("$classificacao: ${lista.size} pessoa(s)")
        }
    }
    
    fun compararIMCs() {
        if (pessoas.size < 2) {
            println("\n⚠️  Precisa de pelo menos 2 pessoas para comparar.")
            return
        }
        
        println("\n🏆 COMPARAÇÃO DE IMCs")
        println("-".repeat(40))
        
        val pessoasComIMC = pessoas.map { it to it.calcularIMC() }
        val sorted = pessoasComIMC.sortedByDescending { it.second }
        
        println("RANKING (Maior para menor IMC):")
        sorted.forEachIndexed { index, (pessoa, imc) ->
            println("${index + 1}º - ${pessoa.nome}: ${"%.2f".format(imc)} (${pessoa.classificarIMC()})")
        }
    }
    
    fun exportarDados() {
        if (pessoas.isEmpty()) {
            println("\n📭 Nenhum dado para exportar.")
            return
        }
        
        try {
            val arquivo = java.io.File("imc_dados_${System.currentTimeMillis()}.csv")
            arquivo.printWriter().use { out ->
                out.println("Nome,Idade,Peso,Altura,IMC,Classificacao")
                pessoas.forEach { pessoa ->
                    val imc = pessoa.calcularIMC()
                    out.println("\"${pessoa.nome}\",${pessoa.idade},${pessoa.peso},${pessoa.altura},${"%.2f".format(imc)},\"${pessoa.classificarIMC()}\"")
                }
            }
            println("\n✅ Dados exportados para: ${arquivo.absolutePath}")
        } catch (e: Exception) {
            println("\n❌ Erro ao exportar: ${e.message}")
        }
    }
    
    fun executar() {
        while (true) {
            limparTela()
            mostrarMenu()
            
            print("\nEscolha uma opção: ")
            when (scanner.nextLine()) {
                "1" -> calcularIMC()
                "2" -> mostrarHistorico()
                "3" -> mostrarEstatisticas()
                "4" -> compararIMCs()
                "5" -> exportarDados()
                "6" -> {
                    println("\n👋 Até logo!")
                    break
                }
                else -> println("\n❌ Opção inválida!")
            }
            
            if (scanner.hasNextLine()) {
                print("\nPressione Enter para continuar...")
                scanner.nextLine()
            }
        }
        scanner.close()
    }
}

fun main() {
    val calculadora = CalculadoraIMC()
    calculadora.executar()
}
