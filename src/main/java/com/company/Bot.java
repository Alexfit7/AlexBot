package com.company;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.CallbackQuery;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.InlineKeyboardButton;
import com.pengrad.telegrambot.model.request.InlineKeyboardMarkup;
import com.pengrad.telegrambot.request.EditMessageText;
import com.pengrad.telegrambot.request.SendMessage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.stream.Stream;

public class Bot {
    private static final long ADMIN_ID = 8391942345L;
    private static final int AMOUNT_OF_DAYS = 7;
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(21, 0);


    private Users users = new Users();
    private final TelegramBot bot;


    public Bot(TelegramBot bot) { // Сохраняет объект бота,Загружает пользователей из файла
        this.bot = bot;
        users.loadFromFile();
    }

    public void process(Update update) { // главный метод, точка входа, сюда приходит любое событие
        CallbackQuery callbackQuery = update.callbackQuery(); // кнопка
        if (callbackQuery == null) {
            processMessage(update.message().from().id(), update.message().text());//
        } else {
            processCallback(
                    callbackQuery.maybeInaccessibleMessage().chat().id(),
                    callbackQuery.maybeInaccessibleMessage().messageId(),
                    callbackQuery.data()
            );
        }
    }

    private void processMessage(long id, String text) { // обработка соообщений от пользователя
        FileOperations.saveLog(id + " (text): " + text);
        if (text.equals("/start")) {
            if (ADMIN_ID == id) {
                InlineKeyboardButton button = new InlineKeyboardButton("Записи").callbackData("all_workouts");
                InlineKeyboardMarkup markup = new InlineKeyboardMarkup(button);
                sendMessage(id, "Добро пожаловать, Алекс !", markup);
                return;
            }
            if (users.isUserExist(id)) {
                sendMenu(id);
            } else {
                sendMessage(id, "Добро пожаловать!\nВведите Ваше имя:");
                users.createUser(id);
            }
        } else if (users.isUserExist(id)) {
            if (!users.isUserNameSet(id)) {
                users.setUserName(id, text);
                sendMessage(id, text + ", Вы успешно зарегистрированы!");
                sendMenu(id);
            }
        }
    }

    private void sendMenu(long id) {
        InlineKeyboardButton button = new InlineKeyboardButton("Записаться").callbackData("new");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(button);
        sendMessage(id, "Меню", markup);
    }

    private void processCallback(long id, int messageId, String data) {     //обработка нажатия Кнопок
        FileOperations.saveLog(id + " (callback): " + data);

        String[] split = data.split(" ");
        String command = split[0];
        switch (command) {
            case "new" -> selectDay(id, messageId);
            case "menu" -> menu(id, messageId);
            case "select_time" -> selectTime(id, messageId, split[1]);
            case "create_workout" -> createWorkout(id, messageId, split[1]);
            case "show_user_workouts" -> showUserWorkouts(id, messageId);
            case "all_workouts" -> allWorkouts(messageId);
            case "remove" -> remove(messageId, split[1]);
            case "cancel_workout" -> cancelWorkout(id, messageId, split[1]);
        }
    }

    private void allWorkouts(int messageId) {
        InlineKeyboardButton[][] buttons = users.getAllWorkouts()
                .map(d -> createOneLineButton(formatDateTime(d), "remove " + d))
                .toArray(InlineKeyboardButton[][]::new);
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(buttons);
        editMessage(ADMIN_ID, messageId, "Список записей:", markup);
    }

    private void remove(int messageId, String dateTime) {
        LocalDateTime localDateTime = LocalDateTime.parse(dateTime);
        users.removeWorkout(localDateTime);
        allWorkouts(messageId);
    }

    private void menu(long id, int messageId) {
        InlineKeyboardButton[] createButton = createOneLineButton("Записаться", "new");
        InlineKeyboardButton[] userWorkoutsButton = createOneLineButton("Мои записи", "show_user_workouts");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(createButton, userWorkoutsButton);
        editMessage(id, messageId, "Меню", markup);
    }

    private void selectDay(long id, int messageId) {
        InlineKeyboardButton[][] buttons = Stream.iterate(LocalDate.now(), d -> d.plusDays(1))
                .limit(AMOUNT_OF_DAYS)
                .map(d -> createOneLineButton(formatDate(d), "select_time " + d))
                .toArray(InlineKeyboardButton[][]::new);
        InlineKeyboardButton[][] newButtons = addBackButton(buttons, "menu");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(newButtons);
        editMessage(id, messageId, "Выберите дату", markup);
    }

    private void selectTime(long id, int messageId, String date) {
        LocalDate localDate = LocalDate.parse(date);
        InlineKeyboardButton[][] buttons = Stream.iterate(START_TIME, t -> !t.isAfter(END_TIME), t -> t.plusHours(1))
                .filter(t -> users.isDateTimeAvailable(LocalDateTime.of(localDate, t)))
                .map(t -> createOneLineButton(t.toString(), "create_workout " + date + "T" + t))
                .toArray(InlineKeyboardButton[][]::new);
        buttons = addBackButton(buttons, "new");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(buttons);
        editMessage(id, messageId, "Выберите время", markup);
    }

    private void createWorkout(long id, int messageId, String dateTime) {
        LocalDateTime localDateTime = LocalDateTime.parse(dateTime);
        if (!users.isDateTimeAvailable(localDateTime)) {
            InlineKeyboardButton button = new InlineKeyboardButton("Назад").callbackData("select_time " + localDateTime.toLocalDate());
            InlineKeyboardMarkup markup = new InlineKeyboardMarkup(button);
            editMessage(id, messageId, "Время недоступно !", markup);
            return;
        }
        users.addWorkout(id, localDateTime);
        sendMessage(ADMIN_ID, users.getUserName(id) + " записался на " + formatDateTime(localDateTime));
        String message = users.getUserName(id) + ", Вы успешно записаны на тренировку "
                + localDateTime.getDayOfMonth() + " "
                + localDateTime.getMonth().getDisplayName(TextStyle.FULL, Locale.of("ru")) + " на "
                + localDateTime.getHour() + ":00";
        InlineKeyboardButton[] oneLineButton = createOneLineButton("Меню", "menu");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(oneLineButton);
        editMessage(id, messageId, message, markup);
    }


    private InlineKeyboardButton[][] addBackButton(InlineKeyboardButton[][] buttons, String callback) {
        InlineKeyboardButton[][] newButtons = new InlineKeyboardButton[buttons.length + 1][];
        System.arraycopy(buttons, 0, newButtons, 0, buttons.length);
        newButtons[buttons.length] = createOneLineButton("Назад", callback);
        return newButtons;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        String time = dateTime.toLocalTime().toString();
        return formatDate(dateTime.toLocalDate()) + " на " + time;
    }


    private String formatDate(LocalDate date) {
        String weekDay = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("ru"));
        weekDay = weekDay.substring(0, 1).toUpperCase() + weekDay.substring(1);
        String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.of("ru"));
        return weekDay + " - " + date.getDayOfMonth() + " " + month;
    }

    private void editMessage(long id, int messageId, String text, InlineKeyboardMarkup markup) { // изменяет сообщение и текст на кнопке
        FileOperations.saveLog("bot to " + id + ": " + text);
        bot.execute(new EditMessageText(id, messageId, text).replyMarkup(markup)); // ЛЮБОЕ ДЕЙСИТТВИЕ В БОТЕ EXECUTE
    }

    private void showUserWorkouts(long id, int messageId) {
        InlineKeyboardButton[][] buttons = users.getUserWorkouts(id).stream()
                .sorted()
                .map(d -> createOneLineButton(
                        formatDateTime(d) + " ❌",
                        "cancel_workout " + d))
                .toArray(InlineKeyboardButton[][]::new);
        buttons = addBackButton(buttons, "menu");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(buttons);
        editMessage(id, messageId, "Ваши предстоящие тренировки:", markup);
    }

    private void cancelWorkout(long id, int messageId, String dateTime) {
        LocalDateTime localDateTime = LocalDateTime.parse(dateTime);
        users.removeWorkout(localDateTime);
        // Уведомление админу
        sendMessage(ADMIN_ID,
                users.getUserName(id) + " отменил запись на " + formatDateTime(localDateTime));
        // Обновляем список пользователя
        showUserWorkouts(id,messageId);
    }

    private InlineKeyboardButton[] createOneLineButton(String text, String callback) {
        InlineKeyboardButton button = new InlineKeyboardButton(text).callbackData(callback);
        return new InlineKeyboardButton[]{button};
    }

    private void sendMessage(long id, String text) {
        FileOperations.saveLog("bot to " + id + ": " + text);
        bot.execute(new SendMessage(id, text));
    }

    private void sendMessage(long id, String text, InlineKeyboardMarkup markup) {
        FileOperations.saveLog("bot to " + id + ": " + text);
        bot.execute(new SendMessage(id, text).replyMarkup(markup));
    }
}
