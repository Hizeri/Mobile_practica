ПРАКТИЧЕСКАЯ РАБОТА №6 — FRAGMENT
Готовые учебные задания на Java, номер по списку: 20.

Основа: исходный проект Practice6 пользователя.
В проекте 4 модуля:
  app — исходный стандартный модуль (оставлен без изменения).
  FragmentApp — раздел 1 методички: фрагмент, список дел и статусы, Bundle(20).
  FragmentManagerApp — разделы 2–3: два фрагмента, список стран,
      детальная информация, общая ShareViewModel/LiveData,
      FragmentManager.replace(), addToBackStack(), popBackStack().
  ResultApiFragmentApp — раздел 3: Fragment Result API,
      DataFragment, BottomSheetDialogFragment и результат в Activity.

КАК ОТКРЫТЬ:
1. Распаковать архив в отдельную папку.
2. Открыть папку Practice6_Finished в Android Studio (File > Open).
3. Дождаться Gradle Sync. Если спросит Android SDK — указать свой SDK.
4. Вверху Android Studio выбрать Run Configuration для нужного модуля:
   FragmentApp, FragmentManagerApp или ResultApiFragmentApp.
   Если конфигураций нет: Run > Edit Configurations > + > Android App,
   в поле Module выбрать нужный модуль.
5. Запустить на эмуляторе или телефоне.

ПРОВЕРКА:
FragmentApp: экран с номером 20 и списком дел, галочки изменяют счётчик.
FragmentManagerApp: нажать страну, увидеть её описание, нажать «К списку»
    или системную кнопку Back; список восстановится из бэк-стека.
ResultApiFragmentApp: ввести текст, нажать «Показать Bottom Sheet»;
    в нижнем диалоге будет тот же текст. Кнопка «Передать в Activity»
    демонстрирует получение результата на уровне Activity.

КОНТРОЛЬНОЕ ЗАДАНИЕ:
Перенос CatWorld на фрагменты, профиль и навигация НЕ включены.
Эта часть выполняется отдельно после учебных заданий.

Примечание: версии Android Gradle Plugin, Gradle и compileSdk сохранены
из исходного проекта. Для сборки необходима совместимая версия JDK,
настроенная в Android Studio для данного проекта.
