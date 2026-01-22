
fun fib(n:Int): Int {
    if (n == 1)
        return 1
    if (n == 2)
        return 1
    return fib(n-1) + fib(n-2)
}



fun main(args : Array<String>) {
    println(fib(10))
}