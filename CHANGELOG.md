# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.10.1] - 2026-12-23

- Weekly tasks count records edited later: a note added to a record made earlier now completes «5 records with a note» (#33).
- The furniture in the burrow is one and a half times bigger and stands in new places, so the pets don't hide it (#32).

<!-- tg
Мебель в норке стала крупнее и стоит по-новому: питомцы её больше не загораживают
Задания недели засчитываются и после правки записи – например, если заметку добавили позже
-->

## [1.10.0] - 2026-12-18

- Money can come on any schedule: monthly on a date, weekly, every two weeks or every N days, weeks or months counted from the day it last came – a few times a week or once in two months; the ration, the budget and the chronicle follow it (#21).
- The daily ration can be turned off for an income too irregular to budget: the home page then shows what came in and went out (#30).
- The chronicle shows income by category: «Where it goes / Where it comes from» in Categories; the «spent» and «came in» tiles open them (#30).
- A spend can be typed in another currency at the rate you exchanged at – for trips: pick the currency above the amount, it converts by itself and the journal shows both sums (#28).
- A regular payment can have a time of day: a salary paid at noon is not in the ration in the morning (#24).
- Wishes: a wish is marked bought only when the purchase is saved, at the price really paid; a decided wish can be edited, taken back to the attic or deleted (#27).
- Settings: the budget, the ration and currencies are three short sections instead of one long one.

<!-- tg
Деньги могут приходить по любому расписанию: раз в месяц, каждую неделю, раз в 2 недели или раз в N дней, недель, месяцев. Паёк при нерегулярном доходе можно выключить.
В летописи видно, откуда пришли деньги, по категориям. Траты в поездке можно записывать в валюте по своему курсу.
У регулярного платежа есть время: зарплата к обеду не попадёт в утренний паёк. Купленные и отпущенные желания теперь можно поправить, вернуть на чердак или удалить.
-->

## [1.9.0] - 2026-12-12

- The chronicle has «Dates»: pick any days on a calendar, say from the 5th to the 10th of December, and see the spending, income, categories and habits of just those days; tap the dates to change them (#31). «All time» is now «All», so all five fit on the screen.

<!-- tg
В летописи появилась кнопка «Даты»: выберите в календаре любые дни, например с 5 по 10 декабря, и посмотрите траты, доходы и категории только за них.
-->

## [1.8.0] - 2026-12-08

- «Worth it?» can be turned off (Settings → The burrow: step the days down to «never») or asked only of spends from a set sum; with it off, the weekly «Answer 4» quest no longer comes up (#29).
- «Make a payment» on a debt has «All of it» to fill in what is left (#25).

<!-- tg
Вопрос «Стоило того?» теперь можно выключить или задавать только о крупных тратах: Настройки → Норка.
В платеже по долгу появилась кнопка «Всю сумму».
-->

## [1.7.2] - 2026-12-04

### Fixed
- **"Review 2 subscriptions in the cellar" can be done (#26):** the cellar asked about a subscription only once every 90 days, so in most weeks the task had nothing to review. While the task is on, the cellar now asks about any subscription not yet reviewed this week. The task is no longer dealt to anyone with fewer than two subscriptions.

<!-- tg
Pennyling 1.7.2: задание «Проверить 2 подписки в погребе» теперь выполнимо – пока оно идёт, погреб спрашивает о любой подписке, которую на этой неделе ещё не проверяли.
Если подписок меньше двух, такое задание больше не выпадает.
-->

## [1.7.1] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.7.0] - 2026-11-26

### Added
- **Accounts in other currencies (#3):** mark the currencies you keep money in under Settings → "The month and budget" → "Other currencies" and set each one's rate, then give an account that currency (a savings pot in euros, say). The account keeps its balance in its own currency. A record on it is typed in that currency, and the sum in the main currency is filled in by the rate, which you can correct to what the bank charged. A transfer between currencies asks what arrived. The budget, the ration and the chronicle still count everything in the main currency, and the totals of accounts count foreign ones by the rate.
- **Progress of the week's tasks (#7):** each unfinished task shows how far along it is ("2 of 4") with a thin bar, and the burrow's task line says it too.

### Fixed
- **"Answer 4 «Worth it?»" now counts (#20):** answers counted by the day the record was made, which is always a week or more back, so the task almost never filled. They count by the day of the answer now. Answers given before this update can't be counted, because their day wasn't kept.

<!-- tg
Счета в других валютах: копилка в евро, карта в долларах – курс задаётся в настройках, а бюджет считается в основной валюте
У заданий недели виден прогресс: «2 из 4»
Задание «Ответить на 4 „Стоило того?“» теперь засчитывается
-->

## [1.6.0] - 2026-11-22

### Added
- **A snow day can be marked afterwards (#18):** the burrow offers to mark yesterday if nothing was spent and it wasn't marked; any earlier day without spending is marked (or unmarked) from the journal's calendar. It pays crumbs and counts for the week's tasks like one marked on the day.

<!-- tg
Снежный день можно отметить задним числом: вчерашний – прямо в Норке, любой прошлый день без трат – в календаре Журнала
-->

## [1.5.0] - 2026-11-20

### Added
- **Ten keepers for categories of your own:** a frog, a stoat, a lynx kitten, a bear cub, a fawn, a snail, a robin, a wolf pup, a capybara and a red panda. Pick one when you make a category or edit it: its egg comes with the category's first record and hatches from its records. They don't turn up in jars or at the fair.
- **A new category right from a record:** the "+ New" tile after the categories, with a keeper to choose.

### Changed
- **Spending from a savings pot leaves the daily ration alone:** a big one-off from an account of the "Savings" kind no longer sinks the day's ration (#17, #12).
- **The record form:** the account, the day and "Where, what, why" come right under the amount, the categories after them (#9).
- **Names under the category icons** in every category picker: the crow's records and regular payments too (#13).

### Fixed
- The day opened under the calendar now scrolls and shows all its records (#16).
- The keyboard no longer covers "Where, what, why": the page moves up and the amount keypad steps aside while typing (#14).

<!-- tg
Для своих категорий – десять новых хранителей: лягушка, горностай, рысёнок, медвежонок, оленёнок, улитка, зарянка, волчонок, капибара и малая панда
Новую категорию можно завести прямо из записи, а траты с копилки больше не съедают дневной паёк
В записи сначала счёт и «Где, что, зачем», под иконками категорий – подписи
Исправлено: в календаре видны все траты дня, клавиатура не закрывает поле заметки
-->

## [1.4.0] - 2026-11-18

### Added
- **Moving to a new phone through Lingvale:** Lingvale can now gather the backups of all our apps into one file and load them back on another phone. Pennyling hands it the same backup file the settings save and takes one back the same way. Only Lingvale signed with our key is answered, loading happens only after you confirm it in Lingvale, and nothing leaves the phone.

<!-- tg
Переезд на новый телефон через Lingvale: деревня собирает копии всех наших приложений в один файл и возвращает их на новом телефоне.
Pennyling отдаёт туда ту же копию, что сохраняют настройки.
-->

## [1.3.1] - 2026-11-17

### Fixed
- **Each egg hatches from its own category:** a keeper's egg now grows only on records of its category, so a transport record no longer hatches the chipmunk of fun. Eggs found for habits and the surprise eggs from a full jar or the fair still warm on every record (#8).

<!-- tg
Яйца в норке теперь вылупляются от записей своей категории: трата на транспорт больше не выведет бурундука за развлечения.
Яйца-сюрпризы из банки и с ярмарки, как и раньше, греются от любых записей.
-->

## [1.3.0] - 2026-11-16

### Added
- **Lingvale, the village of the pets from all our apps:** Pennyling now has a small read-only bridge, so in Lingvale you can build the burrow and its residents move in with their days. The bridge answers only Lingvale signed with our key; it changes nothing and nothing leaves the phone.

<!-- tg
Питомцы Pennyling теперь могут жить в Lingvale – общей деревне наших приложений.
В Lingvale для них можно построить норку, и жильцы переедут туда сами вместе со своими днями.
Данные остаются в Pennyling: деревня их только читает.
-->

## [1.2.1] - 2026-11-16

### Added
- The owl's week in review: a category opens into its records of the week, biggest first, each with its day; "All categories" shows the ones past the top four.

<!-- tg
Новое: в разборе недели можно нажать на категорию и увидеть, из каких трат сложилась сумма. А кнопка «Все категории» покажет не только первые четыре.
-->

## [1.2.0] - 2026-11-16

### Added
- A built-in "Hobbies" spending category with its own keeper, the ferret: its egg turns up with the first record, like every other keeper's (#2). A burrow set up before gets it after "Fun"; a category of your own called "Hobbies" becomes it and keeps its records.
- Categories change places with a long press and a drag, in the category grid of a new record and on the Categories page (#4).

<!-- tg
Новое: категория «Хобби» со своим хранителем – хорьком. Его яйцо появится с первой же записью. Если у вас уже была своя категория «Хобби», она станет этой, записи сохранятся.
Новое: категории можно менять местами – удерживайте одну и перетащите. Работает и на экране записи, и в разделе «Категории».
-->

## [1.1.0] - 2026-11-13

### Added
- A regular payment can repeat on any period: "Custom" sets every N days, weeks, months or years, so a subscription billed every two months fits (#1). The cellar's yearly sum counts it right.

### Fixed
- The "How often" choices wrap onto a second line instead of running off the edge of narrow screens (#1).

<!-- tg
Новое: у регулярного платежа можно задать свой период – раз в сколько угодно дней, недель, месяцев или лет. Например, подписка раз в два месяца.
Исправлено: кнопка «Каждый год» больше не уезжает за край экрана.
-->

## [1.0.0] - 2026-11-11

The first release of Pennyling.

- Records on a big keypad: spending, income and transfers, categories with their keepers, «the usual» in one tap, accounts (cash, card, savings), any day, notes with suggestions.
- The month from payday to payday as a winter: the pantry is the budget, today's ration is what's left divided by the days to payday, with bills still to come kept aside; snow falls outside the burrow window as the month runs out. Snow days for days with no spending.
- 24 pets: 14 category keepers that hatch from the first records in their category and 10 found by good habits, including the legendary pangolin. A team of three doubles crumbs for its own thing; five stages; furniture and surprise eggs at the fair.
- The pantry: jars for goals (a full jar holds an egg), the attic where wishes cool before buying, the cellar of subscriptions and regular payments with reviews and repeating payments found by the magpie, boulders of debt with snowball and avalanche plans, the beaver's dam for the safety cushion.
- «Was it worth it?» a week after a spend; the crow turns bank notifications into ready records; weekly tasks and the owl's review of the week; an evening reminder.
- Statistics in four tabs: the forecast to payday, categories with limits, month by month, a spending calendar, weekdays and hours, joy per coin, little things, favourite places, cost in hours of work, subscriptions a year, personal inflation, net worth, a «what if» calculator and a year in the burrow.
- Six kinds of share cards, a backup file, light and dark themes, Russian and English, 29 currencies, an introduction on every screen.

<!-- tg
Pennyling – учёт денег в уютной норке. Месяц до зарплаты – это зима: бюджет лежит в кладовой, каждый день у вас свой паёк, а к концу месяца за окном выпадает снег.
24 питомца: у каждой категории трат свой хранитель, ещё десять появляются за полезные привычки. Банки для целей, чердак для желаний, погреб подписок, долги и подушка безопасности.
Много статистики, вопрос «Стоило того?» через неделю после покупки и ворона, которая превращает уведомления банка в готовые записи.
-->
