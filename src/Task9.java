import java.util.Scanner;

class Task9 {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        System.out.print("Введите бюджет: ");
        int budget = scan.nextInt();

        System.out.print("Введите цену одной шоколадки: ");
        int price_chocolate = scan.nextInt();

        System.out.print("Введите r (за сколько рублей дают 1): ");
        int r = scan.nextInt();

        System.out.print("Введите f (за сколько фунтов дают 1): ");
        int f = scan.nextInt();

        if (budget < 0 || price_chocolate <= 0 || r <= 0 || f <= 1) {
            System.out.println("Ошибка: проверьте введённые значения.");
            return;
        }

        int bought = budget / price_chocolate;
        int total = bought;

        int free = bought / r;
        total += free;

        int fan = total;
        while (fan >= f) {
            int newchoco = fan / f;
            total += newchoco;
            fan = fan % f + newchoco;
        }

        System.out.println("Без добавки: " + bought);
        System.out.println("Всего: " + total);
    }
}