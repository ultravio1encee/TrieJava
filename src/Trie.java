public class Trie {
    private Trienode root;

    public Trie() {
        root = new Trienode();
    }

    // Получаем индекс для букв а-я
    private int get_charidx(char c) {
        if (c>='а' && c<='я') {
            return c-'а';
        }
        return -1;
    }

    public void insert(String word) {
        if (word==null) {
            System.out.println("Null не является строкой");
            return;
        }
        if (word.isEmpty()) {
            System.out.println("Нельзя добавить пустое слово");
            return;
        }

        Trienode current=root;
        for (int i=0; i<word.length(); i++) {
            char c=word.charAt(i);
            int idx=get_charidx(c);
            if (idx==-1) {
                System.out.println("Данный символ не поддерживается");
                return;
            }
            if (current.children[idx]==null) {
                current.children[idx]=new Trienode();
            }
            current=current.children[idx];
        }
        current.word_end=true;
    }

    public boolean contains(String word) {
        if (word==null) {
            System.out.println("Null не является строкой");
            return false;
        }
        if (word.isEmpty()) {
            System.out.println("Нельзя найти пустое слово");
            return false;
        }

        Trienode current=root;
        for (int i=0; i<word.length(); i++) {
            char c=word.charAt(i);
            int idx=get_charidx(c);
            if (idx==-1) {
                System.out.println("Данный символ не поддерживается");
                return false;
            }
            if (current.children[idx]==null) {
                return false;
            }
            current=current.children[idx];
        }
        return current.word_end;
    }

    public boolean starts_with(String prefix) {
        if (prefix==null) {
            System.out.println("Null не является строкой");
            return false;
        }
        if (prefix.isEmpty()) {
            return true;
        }

        Trienode current=root;
        for (int i=0; i<prefix.length(); i++) {
            char c=prefix.charAt(i);
            int idx=get_charidx(c);
            if (idx==-1) {
                System.out.println("Данный символ не поддерживается");
                return false;
            }
            if (current.children[idx]==null) {
                return false;
            }
            current=current.children[idx];
        }
        return true;
    }

    private int word_count(Trienode node) {
        int total=0;
        if (node.word_end) {
            total=1;
        }
        for (int i=0; i<32; i++) {
            if (node.children[i]!=null) {
                total+=word_count(node.children[i]);
            }
        }
        return total;
    }

    private int fill_withwords(Trienode node, String prefix, String[] result, int index) {
        if (node.word_end) {
            result[index]=prefix;
            index++;
        }
        // обходим детей от а до я, слова собираются в алфавитном порядке
        for (int i=0; i<32; i++) {
            if (node.children[i]!=null) {
                char c= (char)('а'+i);
                index=fill_withwords(node.children[i], prefix + c, result, index);
            }
        }
        return index;
    }

    public String[] get_byprefix(String prefix) {
        if (prefix==null) {
            System.out.println("Null не является строкой");
            return new String[0];
        }
        if (prefix.isEmpty()) {
            System.out.println("Не рекомендуется искать по пустому префиксу");
            return new String[0];
        }

        Trienode current=root;
        for (int i=0; i<prefix.length(); i++) {
            char c=prefix.charAt(i);
            int idx=get_charidx(c);
            if (idx==-1) {
                System.out.println("Данный символ не поддерживается");
                return new String[0];
            }
            if (current.children[idx]==null) {
                return new String[0];
            }
            current=current.children[idx];
        }

        int words_total=word_count(current);
        if (words_total==0) {
            return new String[0];
        }

        String[] result=new String[words_total];
        fill_withwords(current, prefix, result, 0);
        return result;
    }

    public String autocomplete(String prefix) {
        if (prefix==null) {
            System.out.println("Null не является строкой");
            return null;
        }
        String[] words=get_byprefix(prefix);
        if (words.length==0) {
            return null;
        }
        return words[0];
    }

    public void printTree() {
        System.out.println("\nTrie:");
        print_node(root, "", "", true);
    }

    private void print_node(Trienode node, String prefix, String symbol, boolean isRoot) {
        if (isRoot) {
            System.out.println("ROOT");
        } else {
            String mark=node.word_end ? " *" : "";
            System.out.println(prefix + "└── " + symbol + mark);
        }
        // считаем детей, чтобы правильно рисовать ветки (| или пробел)
        int child_count=0;
        for (int i=0; i<32; i++) {
            if (node.children[i]!=null) child_count++;
        }
        if (child_count==0) return;
        // Cобираем индексы не пустых детей, чтобы знать порядок вывода
        int[] kids=new int[child_count];
        int idx=0;
        for (int i=0; i<32; i++) {
            if (node.children[i]!=null) {
                kids[idx++]=i;
            }
        }

        for (int i=0; i<child_count; i++) {
            int child_index=kids[i];
            // Последний ребенок должен быть без |  в отступе
            boolean last=(i ==child_count-1);
            String child_prefix=prefix+(last ? "    " : "│   ");
            char ch=(char)('а'+child_index);
            print_node(node.children[child_index], child_prefix, String.valueOf(ch), false);
        }
    }

    // Сортировка ( все слова в алфавитном порядке)
    public String[] sort_allwords() {
        int total=word_count(root);
        if (total==0) {
            return new String[0];
        }
        String[] result=new String[total];
        fill_withwords(root, "", result, 0);
        return result;
    }

    // Сортировка (слова по префиксу, отсортированные по длине)
    public String[] sort_byshortest(String prefix) {
        String[] words=get_byprefix(prefix);
        if (words.length<=1) {
            return words;
        }
        for (int i=0; i<words.length-1; i++) {
            for (int j=i+1; j<words.length; j++) {
                if (words[i].length()>words[j].length()) {
                    String temp=words[i];
                    words[i]=words[j];
                    words[j]=temp;
                }
            }
        }
        return words;
    }

    public static void main(String[] args) {
        Trie trie=new Trie();
        java.util.Scanner scanner=new java.util.Scanner(System.in);

        while (true) {
            System.out.println("\nМеню");
            System.out.println("1. Добавить слово");
            System.out.println("2. Проверка на наличие слова");
            System.out.println("3. Проверить префикс");
            System.out.println("4. Получить слова по префиксу");
            System.out.println("5. Автодополнение");
            System.out.println("6. Показать дерево");
            System.out.println("7. Показать все слова (по алфавиту)");
            System.out.println("8. Показать слова по префиксу (короткие первыми)");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice;
            try {
                choice=scanner.nextInt();
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("Ошибка: Введите число от 0 до 8.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Введите слово: ");
                    String word=scanner.nextLine().trim();
                    if (word.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }

                    boolean valid=true;
                    for (int i=0; i<word.length(); i++) {
                        char ch=word.charAt(i);
                        if (ch<'а' || ch>'я') {
                            valid=false;
                            break;
                        }
                    }
                    if (!valid) {
                        System.out.println("Ошибка: слово должно содержать только буквы а-я (без ё, пробелов и цифр).");
                        break;
                    }


                    trie.insert(word);
                    break;

                case 2:
                    System.out.print("Введите слово для поиска: ");
                    String w = scanner.nextLine().trim();
                    if (w.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }
                    if (trie.contains(w)) {
                        System.out.println("Слово найдено");
                    } else {
                        System.out.println("Слово не найдено");
                    }
                    break;

                case 3:
                    System.out.print("Введите префикс: ");
                    String pref=scanner.nextLine().trim();
                    if (pref.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }
                    if (trie.starts_with(pref)) {
                        System.out.println("Есть слова с таким префиксом.");
                    } else {
                        System.out.println("Нет слов с таким префиксом.");
                    }
                    break;

                case 4:
                    System.out.print("Введите префикс: ");
                    String p=scanner.nextLine().trim();
                    if (p.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }
                    String[] wordsArr = trie.get_byprefix(p);
                    if (wordsArr.length==0) {
                        System.out.println("Нет слов с таким префиксом.");
                    } else {
                        System.out.print("Найденные слова: ");
                        for (int i =0; i<wordsArr.length; i++) {
                            if (i>0) System.out.print(", ");
                            System.out.print(wordsArr[i]);
                        }
                        System.out.println();
                    }
                    break;

                case 5:
                    System.out.print("Введите префикс для автодополнения: ");
                    String a=scanner.nextLine().trim();
                    if (a.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }
                    String suggestion=trie.autocomplete(a);
                    if (suggestion!=null) {
                        System.out.println("Автодополнение: " +suggestion);
                    } else {
                        System.out.println("Ничего не найдено");
                    }
                    break;

                case 6:
                    trie.printTree();
                    break;

                case 7:
                    String[] allWords=trie.sort_allwords();
                    if (allWords.length==0) {
                        System.out.println("Дерево пустое.");
                    } else {
                        System.out.print("Все слова (по алфавиту): ");
                        for (int i=0; i<allWords.length; i++) {
                            if (i>0) System.out.print(", ");
                            System.out.print(allWords[i]);
                        }
                        System.out.println();
                    }
                    break;

                case 8:
                    System.out.print("Введите префикс для сортировки по длине: ");
                    String prefShort=scanner.nextLine().trim();
                    if (prefShort.isEmpty()) {
                        System.out.println("Ошибка: пустой ввод.");
                        break;
                    }
                    String[] shortFirst=trie.sort_byshortest(prefShort);
                    if (shortFirst.length==0) {
                        System.out.println("Нет слов с таким префиксом.");
                    } else {
                        System.out.print("Слова (короткие первыми): ");
                        for (int i=0; i<shortFirst.length; i++) {
                            if (i>0) System.out.print(", ");
                            System.out.print(shortFirst[i]);
                        }
                        System.out.println();
                    }
                    break;

                case 0:
                    System.out.println("Выход из программы");
                    scanner.close();
                    return;

                default:
                    System.out.println("Неверный выбор. Введите число от 0 до 8.");
            }
        }
    }
}