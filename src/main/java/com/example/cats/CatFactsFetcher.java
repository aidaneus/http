package com.example.cats;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CatFactsFetcher {
    private static final String URL_STRING = "https://raw.githubusercontent.com/netology-code/jd-homeworks/master/http/task1/cats";
    private static final Logger LOG = Logger.getLogger(CatFactsFetcher.class.getName());

    public static void main(String[] args) {
        new CatFactsFetcher().run();
    }

    private void run() {
        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(URL_STRING);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(30000);

            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            String jsonText = json.toString();
            List<CatFact> allFacts = parseJson(jsonText);
            List<CatFact> filteredFacts = filterFacts(allFacts);
            printResults(allFacts, filteredFacts);

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Ошибка при выполнении запроса", e);
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
                if (connection != null) {
                    connection.disconnect();
                }
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Ошибка при закрытии ресурсов", e);
            }
        }
    }

    private List<CatFact> parseJson(String json) {
        List<CatFact> facts = new ArrayList<CatFact>();

        if (json == null || json.length() < 3) {
            return facts;
        }

        // Убираем квадратные скобки
        String content = json.substring(1, json.length() - 1);

        // Разбиваем на объекты
        String[] objects = splitJsonObjects(content);

        for (String obj : objects) {
            CatFact fact = extractCatFact(obj);
            facts.add(fact);
        }

        return facts;
    }

    private String[] splitJsonObjects(String content) {
        List<String> objects = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        int braceCount = 0;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            current.append(c);

            if (c == '{') {
                braceCount++;
            } else if (c == '}') {
                braceCount--;
                if (braceCount == 0) {
                    objects.add(current.toString());
                    current.setLength(0);
                }
            }
        }

        String[] result = new String[objects.size()];
        return objects.toArray(result);
    }

    private CatFact extractCatFact(String obj) {
        CatFact fact = new CatFact();

        // Убираем фигурные скобки
        String clean = obj.replace("{", "").replace("}", "");

        // Разбиваем на поля
        String[] fields = clean.split(",");

        for (String field : fields) {
            String[] keyValue = field.split(":", 2);

            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replace("\"", "");
                String value = keyValue[1].trim().replace("\"", "");
                setFieldValue(fact, key, value);
            }
        }

        return fact;
    }

    private void setFieldValue(CatFact fact, String key, String value) {
        if (key.equals("id")) {
            fact.setId(value);
        } else if (key.equals("text")) {
            fact.setText(value);
        } else if (key.equals("type")) {
            fact.setType(value);
        } else if (key.equals("user")) {
            fact.setUser(value);
        } else if (key.equals("upvotes")) {
            if (!value.equals("null")) {
                try {
                    fact.setUpvotes(Integer.parseInt(value));
                } catch (NumberFormatException e) {
                    fact.setUpvotes(null);
                }
            }
        }
    }

    private List<CatFact> filterFacts(List<CatFact> allFacts) {
        List<CatFact> filtered = new ArrayList<CatFact>();
        for (CatFact fact : allFacts) {
            if (fact.getUpvotes() != null) {
                filtered.add(fact);
            }
        }
        return filtered;
    }

    private void printResults(List<CatFact> allFacts, List<CatFact> filteredFacts) {
        System.out.println("Всего фактов: " + allFacts.size());
        System.out.println("Фактов с голосами (upvotes != null): " + filteredFacts.size());
        System.out.println("\n=== Факты, за которые кто-то проголосовал ===\n");

        if (filteredFacts.isEmpty()) {
            System.out.println("Нет фактов с голосами");
        } else {
            int counter = 1;
            for (CatFact fact : filteredFacts) {
                System.out.println(counter + ". " + fact.getText());
                System.out.println("   Голосов: " + fact.getUpvotes());
                System.out.println("   Пользователь: " + fact.getUser());
                System.out.println();
                counter++;
            }
        }
    }
}