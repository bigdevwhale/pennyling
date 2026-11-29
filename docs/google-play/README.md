# Google Play — всё для ручной публикации

Тексты лежат в `listing/<язык>/*.txt` (копируйте как есть), графика — в `graphics/`, пост о выходе — в `post/`.
Ниже — что вписать в каждое поле Play Console и в каком порядке.

## 0. Перед стартом

- **Нужен AAB, не APK.** Релизный workflow уже кладёт в GitHub Release `Pennyling-v<версия>.aab` рядом с
  `Pennyling.apk`. Для первой загрузки — **`Pennyling-v1.7.0.aab`** из v1.7.0 (счета в других валютах,
  прогресс заданий, #3, #7, #20).
- **Языки.** AAB собирается без разбиения по языкам (`bundle.language.enableSplit = false`), иначе Play
  ставит только язык телефона и переключение языка в настройках перестаёт работать. Не удаляйте этот блок.
- **Регистрация имени пакета.** Play Console при создании приложения пишет «You can't use this package
  name because it hasn't been registered». Порядок
  ([справка Google](https://support.google.com/googleplay/android-developer/answer/16761053)):
  1. Play Console → **Android developer verification** → **Package names** → **Register package name** → `app.pennyling`.
  2. **Select key** → ключ с SHA-256 `18c6e30b334c687a890a0a7f562910bcfd1381fc0e0cde68cd0449ff4fae4d96`
     (сертификат CN=Pennyling, O=Stillcraft — им подписаны все релизы, проверено по `Pennyling.apk` из v1.7.0).
  3. **Upload APK** → скопировать сниппет и запустить workflow **Package registration proof**
     (Actions → Run workflow → вставить сниппет). Он соберёт релизный APK с файлом
     `assets/adi-registration.properties`, подпишет тем же ключом и проверит отпечаток; APK — в артефактах запуска.
  4. Дождаться письма о регистрации, потом создавать приложение.
- **Подпись (Play App Signing).** При первой загрузке выберите **«Использовать свой ключ»** и загрузите ключ
  из того же keystore через PEPK (инструкция в самом диалоге). Тогда APK из GitHub и версия из Play
  обновляют друг друга. Если оставить «Google создаст ключ подписи», они друг на друга не встанут.
- **versionCode** берётся из номера запуска workflow (`github.run_number`), он только растёт — Play это устраивает.
- **Новый личный аккаунт разработчика** (создан после ноября 2023): перед выходом в production нужен
  закрытый тест — минимум 12 тестировщиков, которые не выходят из теста 14 дней подряд. Если аккаунт уже
  прошёл это требование с другими приложениями Stillcraft, можно сразу в production.
- **Политика конфиденциальности** — `PRIVACY.md` в корне (на двух языках). После push ссылка:
  `https://github.com/bigdevwhale/pennyling/blob/main/PRIVACY.md`
- **Автозагрузка из CI** (`.github/workflows/play.yml`) — после каждого успешного Release берёт AAB из
  релиза и отправляет в Play. «What's new»: en-US — из текста релиза (раздел версии в `CHANGELOG.md`),
  ru-RU — из скрытого блока `<!-- tg ... -->` того же раздела, обрезается до 500 символов. Если такой релиз
  на треке уже есть, обновляются только заметки. До первой ручной загрузки workflow не нужен, поэтому:
  1. В репозитории Settings → Environments → создать **`google-play`** с Required reviewer (вы) —
     иначе job запустится без подтверждения сразу после релиза.
  2. Play Console → Users and permissions → пригласить `play-publisher@intense-context-514611-h3.iam.gserviceaccount.com`
     с правом выпускать релизы для Pennyling.
  3. В Google Cloud у пула `github` (Workload Identity Federation) разрешить репозиторию
     `bigdevwhale/pennyling` действовать от имени этого сервисного аккаунта — как для остальных приложений.
  Пока это не сделано, отклоняйте запуск «Google Play» после релиза (или он упадёт на авторизации — без вреда).
  По умолчанию workflow выкладывает в **production**; пока идёт закрытый тест, запускайте его вручную
  с треком `alpha` (closed testing).

## 1. Создание приложения

| Поле | Значение |
|---|---|
| App name | `Pennyling: Cozy Budget Tracker` |
| Default language | English (United States) – en-US |
| App or game | **App** |
| Free or paid | Free |
| Declarations | обе галочки (Developer Program Policies, US export laws) |

**App, а не Game.** Питомцы и норка — оформление; суть — учёт расходов и бюджет до зарплаты. В Finance его найдут
по «budget», «expense tracker», «spending tracker»; среди игр он бы терялся.

**Название.** «Budget tracker» — то, что ищут; «Cozy» отличает от десятков сухих таблиц. В ru-RU —
«Pennyling: учёт расходов» (самый частый запрос). Имя на иконке в обоих языках — Pennyling.

## 2. Store listing → Main store listing

| Поле | en-US | ru-RU (Add translations → Russian) |
|---|---|---|
| App name (≤30) | `listing/en-US/title.txt` | `listing/ru-RU/title.txt` |
| Short description (≤80) | `listing/en-US/short_description.txt` | `listing/ru-RU/short_description.txt` |
| Full description (≤4000) | `listing/en-US/full_description.txt` | `listing/ru-RU/full_description.txt` |
| App icon 512×512 | `graphics/icon-512.png` | та же |
| Feature graphic 1024×500 | `graphics/feature-graphic-en.png` | `graphics/feature-graphic-ru.png` |
| Phone screenshots (2–8) | `graphics/screenshots-en/1…6.png` | `graphics/screenshots-ru/1…6.png` |
| Tablet screenshots | можно не загружать (только телефон, портрет) | — |
| Video | пусто | — |

Длины: названия 30 и 24, короткие описания 77 и 73, полные около 2700 и 2500 символов.

Скриншоты 1080×1920 собирает `tools/play.py` из снимков README (`docs/screenshots/<язык>/*.png`, 1080×2400,
демо-сборка `-Pdemo -Pdemolang=<язык> -Pshots`, `tools/capture.sh`): статус-бар закрашивается чистым (9:41), Play не
берёт картинки длиннее двух ширин, поэтому экран уходит за нижний край под подписью. Подписи — Nunito, шрифт
приложения, кремом и медовым на затемнённой стене норки, под линейкой — жёлудь. Порядок: норка с пайком, питомцы,
журнал, енот-хранитель, летопись, погреб подписок. Баннер и пост — норка, на коврике енот, хомяк и белка.
Иконка — жёлудь на моховом фоне: средние две трети адаптивной иконки, квадрат без скругления (Play скругляет сам).
Как пересобрать:

```bash
python tools/play.py   # графика для Play (нужен pip install pillow)
```

## 3. Store settings

| Поле | Значение |
|---|---|
| App category | App → **Finance** |
| Tags (до 5) | **Personal finance**, **Finance**, **Self-help**, **Lifestyle**, **Productivity** |
| Email address | *ваш публичный email* — обязательно, его увидят все |
| Website | `https://bigdevwhale.github.io/stillcraft/apps/pennyling/` |
| Phone | пусто |
| External marketing | можно оставить включённым |

**Теги.** Personal finance — суть: личный бюджет, траты, паёк до зарплаты. Finance — категория. Self-help —
привычка осознанно тратить: «Стоило того?», чердак желаний, разбор недели. Lifestyle — учёт, встроенный в быт и
превращённый в уютную игру. Productivity — быстрые записи, регулярные платежи, прогноз и статистика. Не брать
Mobile banking, Mobile payment, Loan, Investment, Cryptocurrency, Insurance — этого в приложении нет, а такие теги
вредят выдаче и могут вызвать вопросы о финансовых функциях. Calculator и Notebook — тоже мимо.

**Имя разработчика** (Settings → Developer account) — **Stillcraft**, одинаковое для всех приложений:
тогда Play сам покажет под карточкой «Другие приложения этого разработчика».

## 4. App content (Policy → App content)

**Privacy policy** — URL выше.

**App access** — *All functionality is available without any access restrictions.* (Аккаунтов нет.)

**Ads** — *No, my app does not contain ads.*

**Content rating** (анкета IARC)
- Email — ваш; категория — **All Other App Types** (это не игра).
- Насилия, страха, сексуального контента, ненормативной лексики, наркотиков — **No**.
- **Gambling / simulated gambling** — **No**. Яйца с ярмарки и из полных банок — награда за учёт: крошки только
  зарабатываются честными записями, за деньги ничего не купить.
- **Users interact / share content** — **No** (открытки уходят через системное «Поделиться»).
  **Shares location** — **No**.
- **Digital purchases** — No. **Web browser / unrestricted internet** — No.
- Ожидаемый результат: Everyone / PEGI 3 / 0+.

**Target audience and content**
- Target age: **13–15, 16–17, 18 and over**. Младше 13 не отмечать: иначе действует политика Families с
  отдельными требованиями (и доступ к уведомлениям для детского приложения вызовет вопросы).
- *Could your store listing unintentionally appeal to children?* → **No**: это учёт личных денег — зарплата,
  аренда, подписки, долги; пиксельные зверьки — оформление. Если Google не согласится, ответ меняется на Yes без
  последствий для 13+.

**News apps** — No. **COVID-19** — My app is not a publicly available COVID-19 app.
**Government apps** — No. **Health apps** — No.

**Financial features** — здесь внимательнее, чем в других приложениях. Pennyling — личный учёт: деньги не
переводит, к банкам не подключается, кредитов, платежей, инвестиций и криптовалют нет. Ответ —
*My app doesn't provide any financial features.* Если в списке формы найдётся пункт вида «personal finance
management / budgeting» без лицензирования — можно отметить его; документы о лицензии такой пункт не требует.
Если ревью спросит: «A personal budgeting diary: the user types in their own spending; the app has no connection
to banks, no payments, loans or investments.»

**Data safety**

Нам ничего не приходит, но Play считает «сбором» любую передачу с телефона, в том числе в чужие сервисы.
Честный минимум:

- *Does your app collect or share any of the required user data types?* → **Yes**.
- *Is all of the user data collected by your app encrypted in transit?* → **Yes** (всё по HTTPS).
- *Do you provide a way for users to request that their data is deleted?* → **No** (аккаунтов нет,
  на серверах ничего не хранится; данные удаляются вместе с приложением).
- Типы данных:
  - **Location → Approximate location** — город, угаданный по часовому поясу, и его координаты для погоды в окне
    норки (геокодер Open-Meteo, Open-Meteo / MET Norway). Collected: **Yes**. Shared: **No**.
    **Processed ephemerally: Yes**. Required: **Yes** (погода в настройках не выключается). Purpose: **App functionality**.
- Больше ничего не отмечать: записи, суммы, счета, долги («Financial info»), уведомления банка, которые читает
  ворона («Messages → Other in-app messages» / «App activity»), список приложений-банков — с телефона не уходят.
  Мост в Lingvale — обмен между двумя приложениями на телефоне, без сети. Файл резервной копии и «Поделиться»
  пользователь отправляет сам — по определению Google это не сбор.
- Итог в карточке: «Collects: Location», «No data shared with third parties», «Data is encrypted in transit».

Вариант строже — «No data collected» — формально неверен: координаты города уходят с телефона.

**Advertising ID** — *No* (рекламы и SDK аналитики нет, разрешения `AD_ID` в сборке нет).

**Доступ к уведомлениям (ворона, `BIND_NOTIFICATION_LISTENER_SERVICE`)** — **главный риск ревью.** Отдельной
формы в Play Console нет, но по политике User Data ревьюер смотрит, что доступ нужен для функции приложения и
объяснён до перехода в системные настройки. Так и есть: ворона выключена по умолчанию, экран «Ворона» сначала
объясняет, что она читает уведомления только приложений, отмеченных как банк, и что ничего не уходит с телефона,
и только кнопка «Разрешить читать уведомления» открывает системные настройки. Если спросят:
> Pennyling is a personal budget tracker. The optional «crow» feature turns purchase notifications from the bank
> apps the user marks into draft records the user confirms, so spending doesn't have to be typed by hand. It is off
> until the user grants notification access from a screen that explains it first. Only notifications of the apps
> marked as banks are read; the data stays on the device and is never transmitted.

**Если отклонят:** уберите службу `.notify.Crow` из сборки для Play (`tools:node="remove"` в манифесте или
отдельный флейвор `play`) и спрячьте вход «Ворона» в настройках, когда службы нет. APK на GitHub может остаться
с вороной.

**Прочие разрешения** — особых деклараций не нужно. В release-сборке: `POST_NOTIFICATIONS` (вечерний вопрос и
«Стоило того?»), `INTERNET` (погода), и от WorkManager — `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`,
`ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`. Если Play покажет форму **Foreground service permissions** —
ответ: приложение не запускает своих фоновых служб, разрешение пришло из библиотеки WorkManager.
Местоположения, SMS, контактов, точных будильников и `QUERY_ALL_PACKAGES` нет.

## 5. Pricing & distribution

- Countries / regions: все доступные.
- Free, без встроенных покупок.

## 6. Релиз

1. Testing → **Closed testing** (для нового аккаунта; иначе сразу Production или Internal testing) → Create new release.
2. Загрузить `Pennyling-v1.7.0.aab` из GitHub Release.
3. Release name — номер версии. Release notes:

```
<en-US>
(listing/en-US/release_notes.txt)
</en-US>
<ru-RU>
(listing/ru-RU/release_notes.txt)
</ru-RU>
```

   В `release_notes.txt` сейчас «First release on Google Play» и главное из 1.5–1.7 (≤500 символов).
4. Review release → Start rollout. Первая проверка Google обычно занимает от нескольких дней до недели.
5. После установки из Play проверьте: Настройки → Вид и язык → Русский/English — экран переключается сразу;
   запись траты и паёк; ворона — доступ к уведомлениям открывается и запись из уведомления банка приходит;
   вечерний вопрос приходит в заданный час; за окном норки погода; резервная копия сохраняется и читается.

## Следующие версии

- Ничего отдельно писать не нужно: `play.yml` берёт «What's new» из раздела версии в `CHANGELOG.md`
  (en-US — видимый текст, ru-RU — блок `<!-- tg -->`). Релиз уходит в Play после подтверждения в
  окружении `google-play`. Для версий с `<!-- tg skip -->` ru-RU заметок не будет — пишите обычный блок.
- Скриншоты переснимать, только если поменялись показанные экраны: `tools/capture.sh` → `python tools/play.py`.

## После публикации

Добавьте в README бейдж и ссылку `https://play.google.com/store/apps/details?id=app.pennyling`, строку
«Get it on Google Play» — в заметки релиза (`release.yml`, как в Glow и Windup), ссылку — на страницу сайта.
Пост о выходе — `post/en.md`, `post/ru.md` с картинками `graphics/post-en.png`, `graphics/post-ru.png`.
