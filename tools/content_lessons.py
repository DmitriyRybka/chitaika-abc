# -*- coding: utf-8 -*-
'''
Данные курса, часть 2: 54 урока.

Каждый урок: dict(
  m=модуль, title=название, ph=[id фониксов],
  w="""слова""" — по одному в строке:  text|эмодзи|перевод
       или с явной разбивкой:          text=части через пробел|эмодзи|перевод
       части: "sh" — фоникс sh; "a:a_e" — буква a со звуком a_e; "(e)" — немая буква,
  sight="""слова-исключения""" — тот же формат,
  st=(заголовок, эмодзи, [предложения]) — мини-история только из изученных звуков
)
Слова без явной разбивки делятся автоматически по изученным графемам (см. generate_content.py).
'''

LESSONS = [
    # ======================= МОДУЛЬ 1 =======================
    dict(m=1, title="s, a, t, p", ph=["s", "a", "t", "p"],
         w="""sat|🪑|сидел
at|📍|в, у
tap|🚰|кран; стучать
pat|👋|похлопать
sap|🌳|сок дерева
taps|🚰|краны
pats|🤲|хлопает
past|⏳|мимо; прошлое
spat|💦|плюнул""",
         sight="""a||(артикль) один, какой-то""",
         st=("Pat", "👋", ["Pat sat.", "Pat taps.", "Tap, tap, tap!", "Pat pats a tap."])),

    dict(m=1, title="i, n", ph=["i", "n"],
         w="""pin|📌|булавка
tin|🥫|жестянка
sit|🪑|сидеть
pit|🕳️|яма
tip|💡|кончик; совет
nap|😴|дремать
pan|🍳|сковорода
ant|🐜|муравей
in|📥|в
it|👉|это, оно
pants|👖|штаны
spin|🌀|кружиться
snip|✂️|отрезать""",
         sight="""I|🙋|я
the||(артикль) этот, тот
is||есть, является""",
         st=("Pip and the Pan", "🍳", ["Pip sits in a pan.", "Pip naps.", "An ant is in the pan!", "Pip spins."])),

    dict(m=1, title="c, k, ck", ph=["c", "k", "ck"],
         w="""cat|🐱|кошка
cap|🧢|кепка
can|🥫|банка; мочь
kit|🧰|набор
kick|⚽|пинать
pick|⛏️|выбирать
tick|✔️|галочка
sick|🤒|больной
pack|🎒|упаковать
sack|🛍️|мешок
snack|🍪|перекус
stick|🪵|палка
picnic|🧺|пикник""",
         sight="""to||к, в (направление)""",
         st=("The Cat", "🐱", ["A cat sat in a sack.", "The cat is sick.", "Pip packs a snack.", "Pip kicks a can.", "The cat naps."])),

    dict(m=1, title="e, h", ph=["e", "h"],
         w="""hen|🐔|курица
hat|🎩|шляпа
pen|🖊️|ручка
ten|🔟|десять
net|🥅|сетка
pet|🐶|питомец
neck|🦒|шея
hit|🏏|ударить
hip|🦴|бедро
step|🪜|шаг
tent|⛺|палатка
nest|🪺|гнездо
peck|🐦|клевать""",
         sight="""he|👦|он
his||его
has||имеет, у него есть""",
         st=("The Hen", "🐔", ["The hen is in a nest.", "Ten hens sit in a tent.", "He pets the cat.", "The cat naps in his hat."])),

    dict(m=1, title="r, m, d", ph=["r", "m", "d"],
         w="""red|🔴|красный
rat|🐀|крыса
map|🗺️|карта
man|👨|мужчина
mat|🧘|коврик
dad|👨|папа
ram|🐏|баран
hand|✋|рука (кисть)
sand|🏖️|песок
and|➕|и
desk|🖥️|парта, стол
mint|🌿|мята
drip|💧|капать
trap|🪤|ловушка""",
         sight="""she|👧|она
we|👫|мы
me|🙋|меня, мне""",
         st=("In the Sand", "🏖️", ["Dad and Tim sit in the sand.", "A red ram is in the sand.", "The ram is mad!", "Tim and Dad step in the tent."])),

    dict(m=1, title="g, o", ph=["g", "o"],
         w="""dog|🐶|собака
pot|🍲|кастрюля
top|🔝|верх
hot|🔥|горячий
pig|🐷|свинья
dig|⛏️|копать
egg|🥚|яйцо
got|✋|получил
mop|🧹|швабра
sock|🧦|носок
rock|🪨|камень
pond|🏞️|пруд
dot|⚫|точка
on|🔛|на
not|🚫|не""",
         sight="""go|🚶|идти
no|🙅|нет
be||быть""",
         st=("The Dog and the Pig", "🐶", ["The dog digs in the sand.", "The pig sits on a rock.", "The pot is hot!", "No, dog! Go to the pond!"])),

    dict(m=1, title="u, l", ph=["u", "l"],
         w="""sun|☀️|солнце
cup|☕|чашка
mug|☕|кружка
run|🏃|бежать
nut|🥜|орех
hug|🤗|обнимать
duck|🦆|утка
lip|👄|губа
leg|🦵|нога
lamp|💡|лампа
plum|🫐|слива
lemon|🍋|лимон
truck|🚚|грузовик
up|⬆️|вверх
mum|👩|мама""",
         sight="""so||так
my||мой
was||был""",
         st=("Up, Sun!", "☀️", ["The sun is up.", "A duck runs to the pond.", "Mum and Pip sit on a log.", "Mum has a cup and a lemon.", "Pip hugs Mum."])),

    dict(m=1, title="f, b", ph=["f", "b"],
         w="""fan|🪭|веер
fun|🎉|веселье
fog|🌫️|туман
bat|🦇|летучая мышь
bed|🛏️|кровать
bus|🚌|автобус
bug|🐛|жук
bag|👜|сумка
frog|🐸|лягушка
flag|🚩|флаг
crab|🦀|краб
bun|🥯|булочка
gift|🎁|подарок
bin|🗑️|мусорное ведро""",
         sight="""you|🫵|ты, вы
of||(предлог) из, о""",
         st=("A Frog in a Bag", "🐸", ["Bob gets on the big red bus.", "Bob has a big bag.", "A frog is in the bag!", "The frog hops on the bed.", "It is fun!"])),

    dict(m=1, title="j, z, w", ph=["j", "z", "w"],
         w="""jam|🍓|варенье
jet|✈️|самолёт
jug|🫗|кувшин
jog|🏃|бегать трусцой
zip|🤐|молния (застёжка)
zigzag|↯|зигзаг
web|🕸️|паутина
wet|💦|мокрый
win|🏆|победить
wig|💇|парик
wind|🌬️|ветер
wag|🐕|вилять
swim|🏊|плавать
twin|👯|близнец""",
         sight="""are||есть (мн. ч.)
they|👥|они""",
         st=("Jen and Jim", "👯", ["Jen and Jim are twins.", "They swim in the pond.", "A jet zips up!", "The dog wags and wags."])),

    dict(m=1, title="v, y, x", ph=["v", "y", "x"],
         w="""van|🚐|фургон
vet|👩‍⚕️|ветеринар
vest|🦺|жилет
yes|✅|да
yak|🐂|як
yum|😋|вкусно!
box|📦|коробка
fox|🦊|лиса
six|6️⃣|шесть
mix|🥣|смешивать
ox|🐃|бык
wax|🕯️|воск
fix|🔧|чинить
next|➡️|следующий""",
         sight="""said|💬|сказал
do||делать""",
         st=("The Fox in a Box", "🦊", ["A fox is in a box.", "The fox is sick.", "A vet gets in a van.", "The vet can fix the fox.", "The fox said: yes!"])),

    dict(m=1, title="qu, ff, ll, ss, zz", ph=["qu", "ff", "ll", "ss", "zz"],
         w="""quiz|❓|викторина
quack|🦆|кря
quick|⚡|быстрый
quilt|🛏️|стёганое одеяло
off|📴|выключено, прочь
puff|💨|пых, облачко
cliff|🏔️|утёс
bell|🔔|колокольчик
doll|🪆|кукла
hill|⛰️|холм
well|🪣|колодец; хорошо
kiss|😘|поцелуй
dress|👗|платье
buzz|🐝|жужжать
fizz|🥤|шипеть""",
         sight="""have||иметь
like|👍|нравиться""",
         st=("Jill and the Doll", "🪆", ["Jill has a doll in a red dress.", "They run up the hill.", "Quack, quack! A duck!", "Buzz, buzz! A bug!", "Jill and the doll fell in the moss."])),

    # ======================= МОДУЛЬ 2 =======================
    dict(m=2, title="sh", ph=["sh"],
         w="""ship|🚢|корабль
shop|🏪|магазин
fish|🐟|рыба
dish|🍽️|блюдо
shell|🐚|ракушка
brush|🪥|щётка
cash|💵|наличные
wish|🌠|желание
shut|🚪|закрыть
shed|🛖|сарай
splash|💦|всплеск
flash|📸|вспышка
crash|💥|грохот, авария
shelf|🗄️|полка""",
         sight="""come|👋|приходить
some||немного, несколько""",
         st=("The Fish Shop", "🐟", ["Come to the fish shop!", "Mum gets some fish.", "Pip gets a red shell.", "Splash! A fish!", "Pip has a wish."])),

    dict(m=2, title="ch, tch", ph=["ch", "tch"],
         w="""chip|🍟|чипс
chin|🧔|подбородок
chop|🪓|рубить
chick|🐤|цыплёнок
rich|💰|богатый
much||много
lunch|🥪|обед
bench|🪑|скамейка
chess|♟️|шахматы
chimp|🐒|шимпанзе
catch|🧤|ловить
match|🔥|спичка; матч
kitchen|🍳|кухня
fetch|🎾|принести""",
         sight="""one|1️⃣|один
two|2️⃣|два""",
         st=("Lunch on the Bench", "🥪", ["Chip and Chad sit on a bench.", "They have lunch.", "One chick, two chicks!", "The dog can fetch and catch."])),

    dict(m=2, title="th", ph=["th", "th_v"],
         w="""thin|🥢|тонкий
thick|📚|толстый
bath|🛁|ванна
moth|🦋|мотылёк
cloth|🧣|ткань
math=m a th|🔢|математика
thud|💥|глухой стук
this=th:th_v i s|👉|это
that=th:th_v a t|👈|то
them=th:th_v e m|👥|их, им
then=th:th_v e n|⏭️|потом
with=w i th:th_v|🤝|с (кем-то)""",
         sight="""there|👉|там
where|❓|где""",
         st=("A Bath", "🛁", ["This is a big bath.", "Tom gets in the bath with a duck.", "Then a moth lands on the duck.", "Where is the moth? It is up there!"])),

    dict(m=2, title="ng, nk", ph=["ng", "nk"],
         w="""king|👑|король
ring|💍|кольцо
sing|🎤|петь
wing|🪽|крыло
swing|🛝|качели
long|📏|длинный
song|🎵|песня
bang|💥|бах!
sink|🚰|раковина
pink|🩷|розовый
drink|🥤|пить
bank|🏦|банк
trunk|🐘|хобот; багажник
skunk|🦨|скунс
think|🤔|думать""",
         sight="""what|❓|что
who|🙋|кто""",
         st=("The King Sings", "👑", ["The king has a pink ring.", "He sings a long song.", "Who is on the swing?", "It is a skunk!", "What do you think?"])),

    dict(m=2, title="wh, ph", ph=["wh", "ph"],
         w="""when|⏰|когда
which|🤷|который
whip|🪢|кнут
whisk|🥣|венчик
whiff|👃|дуновение, запах
dolphin|🐬|дельфин
graph|📈|график
elephant|🐘|слон
alphabet|🔤|алфавит
Ralph|👦|Ральф (имя)""",
         sight="""here|📍|здесь
were||были""",
         st=("Ralph and the Dolphin", "🐬", ["Ralph has a pet dolphin.", "When is lunch?", "The dolphin gets a fish.", "Here is an elephant with a long trunk!"])),

    dict(m=2, title="bl, cl, fl, gl, pl, sl", ph=["bl", "cl", "fl", "gl", "pl", "sl"],
         w="""black|⚫|чёрный
block|🧱|кубик
clap|👏|хлопать
clock|🕰️|часы
flat|🫓|плоский
flip|🔄|перевернуть
glad|😊|рад
glass|🥛|стакан
plan|📋|план
plug|🔌|вилка (электр.)
sled|🛷|санки
slip|🫨|поскользнуться
club|♣️|клуб
blanket|🛏️|одеяло""",
         sight="""little|🤏|маленький
put||класть""",
         st=("The Sled", "🛷", ["Glen has a black sled.", "He slips on the hill.", "Glen is glad.", "Clap, clap! Glen and the little sled!"])),

    dict(m=2, title="br, cr, dr, fr, gr, pr, tr", ph=["br", "cr", "dr", "fr", "gr", "pr", "tr"],
         w="""brick|🧱|кирпич
crib|🛏️|детская кроватка
cross|❌|крест; сердитый
drum|🥁|барабан
drop|💧|капля; уронить
fresh|🌿|свежий
grin|😁|ухмылка
grass|🌱|трава
grab|✊|хватать
press|👆|нажимать
print|🖨️|печатать
trip|🧳|поездка
trick|🎩|фокус, трюк
dress|👗|платье""",
         sight="""from||из, от
your||твой, ваш""",
         st=("The Drum", "🥁", ["Fred has a drum.", "Bang, bang! The drum is fun!", "Fred drops the drum on the grass.", "Fred grins and grabs the drum."])),

    dict(m=2, title="sc, sk, sm, sn, sp, st, sw", ph=["sc", "sk", "sm", "sn", "sp", "st", "sw"],
         w="""scab|🩹|ссадина
scan|📠|сканировать
skip|⏭️|прыгать, пропускать
skin|✋|кожа
skid|🚗|занос
smell|👃|запах; нюхать
smash|💥|разбить
snap|📸|щёлк
spot|🔴|пятно
spell|🔤|писать по буквам
stop|🛑|стоп
stamp|📮|марка; топать
swift|🐦|быстрый
swept|🧹|подмёл""",
         sight="""small|🐭|маленький
any||любой, какой-нибудь""",
         st=("Stop!", "🛑", ["Stan skips on the hill.", "Stop, Stan! A frog!", "No, it is a small stick.", "Stan swept the stick off the step."])),

    dict(m=2, title="nd, nt, mp, lt, ft", ph=["nd", "nt", "mp", "lt", "ft"],
         w="""end|🔚|конец
bend|↪️|сгибать
send|📤|отправить
plant|🌱|растение
hunt|🔍|охотиться
camp|🏕️|лагерь
jump|🦘|прыгать
bump|🤕|шишка, удар
belt|🥋|пояс
melt|🫠|таять
raft|🛶|плот
left|⬅️|левый
soft|🧸|мягкий
lift|🛗|лифт; поднимать""",
         sight="""want||хотеть
again|🔁|снова""",
         st=("Camp", "🏕️", ["We camp at the pond.", "Dad sets up the tent.", "Ben can jump on the raft.", "Bump! Ben is wet!", "Ben wants to jump again."])),

    dict(m=2, title="-s, -es", ph=["s_z", "es"],
         w="""dogs=d o g s:s_z|🐕|собаки
bugs=b u g s:s_z|🐛|жуки
beds=b e d s:s_z|🛏️|кровати
pens=p e n s:s_z|🖊️|ручки
legs=l e g s:s_z|🦵|ноги
hens=h e n s:s_z|🐔|курицы
bags=b a g s:s_z|👜|сумки
boxes=b o x es|📦|коробки
foxes=f o x es|🦊|лисы
dishes=d i sh es|🍽️|тарелки
wishes=w i sh es|🌠|желания
buses=b u s es|🚌|автобусы
glasses=gl a ss es|👓|очки""",
         sight="""does||делает""",
         st=("Six Foxes", "🦊", ["Six foxes sit in six boxes.", "Ten dogs run to the foxes.", "The foxes jump on the buses!", "The dogs have wet legs."])),

    dict(m=2, title="-ed, -ing", ph=["ed", "ing"],
         w="""jumped=j u mp ed|🦘|прыгнул
landed=l a nd ed|🛬|приземлился
kicked=k i ck ed|⚽|пнул
melted=m e lt ed|🫠|растаял
rested=r e st ed|😌|отдохнул
filled=f i ll ed|🫗|наполнил
jumping=j u mp ing|🤸|прыгающий
fishing=f i sh ing|🎣|рыбалка
swimming=sw i m m ing|🏊|плавание
running=r u n n ing|🏃|бег
singing=s i ng ing|🎤|пение
camping=c a mp ing|🏕️|поход""",
         sight="""friend|🤝|друг""",
         st=("Fishing", "🎣", ["Ben and his friend went fishing.", "Ben's dog jumped in the pond.", "Splash! The fish swam off.", "Then they rested on the sand, singing."])),

    # ======================= МОДУЛЬ 3 =======================
    dict(m=3, title="a_e — волшебная e", ph=["a_e"],
         w="""cake=c a:a_e k (e)|🎂|торт
lake=l a:a_e k (e)|🏞️|озеро
game=g a:a_e m (e)|🎮|игра
gate=g a:a_e t (e)|🚪|ворота
plane=pl a:a_e n (e)|✈️|самолёт
snake=sn a:a_e k (e)|🐍|змея
grape=gr a:a_e p (e)|🍇|виноград
cave=c a:a_e v (e)|🕳️|пещера
name=n a:a_e m (e)|📛|имя
make=m a:a_e k (e)|🔨|делать
safe=s a:a_e f (e)|🔒|безопасный
skate=sk a:a_e t (e)|⛸️|кататься на коньках
shape=sh a:a_e p (e)|🔷|форма
tape=t a:a_e p (e)|📼|лента, скотч""",
         sight="""says|💬|говорит""",
         st=("A Cake at the Lake", "🎂", ["Kate and Jake went to the lake.", "Kate made a big cake.", "A snake came to the cake!", "Jake said: go, snake!", "The snake went back in the cave."])),

    dict(m=3, title="i_e — волшебная e", ph=["i_e"],
         w="""bike=b i:i_e k (e)|🚲|велосипед
kite=k i:i_e t (e)|🪁|воздушный змей
five=f i:i_e v (e)|5️⃣|пять
nine=n i:i_e n (e)|9️⃣|девять
line=l i:i_e n (e)|➖|линия
pine=p i:i_e n (e)|🌲|сосна
ride=r i:i_e d (e)|🚴|ехать верхом
slide=sl i:i_e d (e)|🛝|горка
smile=sm i:i_e l (e)|😊|улыбка
time=t i:i_e m (e)|⏰|время
white=wh i:i_e t (e)|⚪|белый
fire=f i:i_e r (e)|🔥|огонь
hide=h i:i_e d (e)|🙈|прятаться
bite=b i:i_e t (e)|🦷|кусать""",
         sight="""buy|🛒|покупать""",
         st=("Mike's Kite", "🪁", ["Mike has a white kite.", "He rides his bike to the hill.", "The kite is up, up, up!", "Mike smiles.", "It is time to ride back."])),

    dict(m=3, title="o_e — волшебная e", ph=["o_e"],
         w="""home=h o:o_e m (e)|🏠|дом
bone=b o:o_e n (e)|🦴|кость
rose=r o:o_e s:s_z (e)|🌹|роза
nose=n o:o_e s:s_z (e)|👃|нос
hole=h o:o_e l (e)|🕳️|дыра
rope=r o:o_e p (e)|🪢|верёвка
stone=st o:o_e n (e)|🪨|камень
joke=j o:o_e k (e)|😂|шутка
smoke=sm o:o_e k (e)|💨|дым
globe=gl o:o_e b (e)|🌍|глобус
note=n o:o_e t (e)|🎵|записка; нота
phone=ph o:o_e n (e)|📱|телефон
hope=h o:o_e p (e)|🤞|надеяться""",
         sight="""both||оба""",
         st=("The Dog and the Bone", "🦴", ["Rex has a bone.", "He digs a hole next to the rose.", "He hides the bone in the hole.", "Rex can smell the bone with his nose!"])),

    dict(m=3, title="u_e, e_e", ph=["u_e", "e_e"],
         w="""cube=c u:u_e b (e)|🧊|кубик
tube=t u:u_e b (e)|🧪|трубка
mule=m u:u_e l (e)|🫏|мул
cute=c u:u_e t (e)|🥰|милый
June=J u:u_e n (e)|📅|июнь
flute=fl u:u_e t (e)|🪈|флейта
rule=r u:u_e l (e)|📏|правило
use=u:u_e s:s_z (e)|🛠️|использовать
these=th:th_v e:e_e s:s_z (e)|👇|эти
Pete=P e:e_e t (e)|👦|Пит (имя)
theme=th e:e_e m (e)|🎨|тема
Steve=St e:e_e v (e)|👨|Стив (имя)""",
         sight="""people|👥|люди""",
         st=("Pete's Flute", "🪈", ["Pete has a flute.", "In June he makes a tune.", "These mules like the tune.", "The cute mules smile at Pete."])),

    dict(m=3, title="ai, ay", ph=["ai", "ay"],
         w="""rain|🌧️|дождь
train|🚂|поезд
snail|🐌|улитка
tail|🐾|хвост
paint|🎨|краска
mail|📬|почта
nail|💅|гвоздь; ноготь
play|🎲|играть
day|☀️|день
say|💬|сказать
tray|🍽️|поднос
hay|🌾|сено
gray|🩶|серый
stay|🏠|оставаться
May|🌸|май""",
         sight="""Mr|👨|мистер
Mrs|👩|миссис""",
         st=("A Rainy Day", "🌧️", ["It is a gray day.", "Rain, rain, go away!", "A snail is on the train.", "Mrs Gray says: stay and play.", "We paint a snail with a long tail."])),

    dict(m=3, title="ee, ea", ph=["ee", "ea"],
         w="""tree|🌳|дерево
bee|🐝|пчела
sheep|🐑|овца
feet|🦶|ступни
green|🟢|зелёный
queen|👑|королева
sleep|😴|спать
seed|🌰|семечко
sea|🌊|море
tea|🍵|чай
leaf|🍃|лист
eat|🍽️|есть
read|📖|читать
beach|🏖️|пляж
peach|🍑|персик""",
         sight="""water|💧|вода""",
         st=("At the Sea", "🌊", ["We go to the beach. We see the sea.", "Dad and I eat a peach.", "Mum has a cup of tea.", "A green tree is on the beach.", "A bee sleeps on a leaf."])),

    dict(m=3, title="oa, ow", ph=["oa", "ow"],
         w="""boat|⛵|лодка
goat|🐐|коза
coat|🧥|пальто
road|🛣️|дорога
soap|🧼|мыло
toast|🍞|тост
float|🛟|плавать на поверхности
snow|❄️|снег
bow|🎀|бант
crow|🐦‍⬛|ворона
grow|🌱|расти
slow|🐢|медленный
window|🪟|окно
yellow|🟡|жёлтый
show|🎭|показывать""",
         sight="""old|👴|старый
cold|🥶|холодный""",
         st=("The Goat in a Coat", "🐐", ["It is cold. Snow is on the road.", "An old goat has a yellow coat.", "The goat sits in a slow boat.", "A crow can see the goat from the window."])),

    dict(m=3, title="ie, igh", ph=["ie", "igh"],
         w="""pie|🥧|пирог
tie|👔|галстук
lie|🛌|лежать
cried=cr ie d|😢|плакал
fried=fr ie d|🍳|жареный
light|💡|свет
night|🌙|ночь
high|🔝|высоко
right|➡️|правый; правильно
fight|🥊|драться
bright|☀️|яркий
flight|✈️|полёт
sigh|😮‍💨|вздох
might|💪|сила; мочь""",
         sight="""eight|8️⃣|восемь""",
         st=("Night Light", "🌙", ["It is night.", "Dad lights a light.", "It is high and bright.", "We eat eight pies.", "Then we sleep. Night, night!"])),

    dict(m=3, title="y = «ай» и «и»", ph=["y_i", "y_ee"],
         w="""fly=fl y:y_i|🪰|летать; муха
sky=sk y:y_i|🌌|небо
cry=cr y:y_i|😢|плакать
dry=dr y:y_i|🏜️|сухой
try=tr y:y_i|💪|пытаться
spy=sp y:y_i|🕵️|шпион
why=wh y:y_i|❓|почему
happy=h a p p y:y_ee|😀|счастливый
funny=f u n n y:y_ee|🤪|смешной
puppy=p u p p y:y_ee|🐶|щенок
bunny=b u n n y:y_ee|🐰|кролик
sunny=s u n n y:y_ee|🌤️|солнечный
candy=c a n d y:y_ee|🍬|конфета""",
         sight="""busy|🐝|занятой""",
         st=("A Happy Puppy", "🐶", ["It is a sunny day.", "A funny puppy runs on the grass.", "A bunny hops by.", "The puppy tries to catch it.", "Why? He is happy!"])),

    dict(m=3, title="ue, ew", ph=["ue", "ew"],
         w="""blue|🔵|синий
glue|🧴|клей
clue|🔍|подсказка
true|✔️|правда
Sue|👧|Сью (имя)
new|🆕|новый
few||несколько
chew|🍬|жевать
grew|📈|вырос
stew|🍲|рагу
screw=sc r ew|🔩|винт
crew|👥|команда
flew|🕊️|летел
drew|✏️|рисовал""",
         sight="""shoe|👟|туфля""",
         st=("Sue's New Shoe", "👟", ["Sue has a new blue shoe.", "A crow flew off with it!", "Sue drew a map. It is a clue.", "The shoe is in the tree. True!"])),

    dict(m=3, title="oo — долгое и короткое", ph=["oo", "oo_u"],
         w="""moon|🌙|луна
spoon|🥄|ложка
food|🍲|еда
pool|🏊|бассейн
zoo|🦁|зоопарк
boot|👢|сапог
roof|🏠|крыша
tooth|🦷|зуб
broom|🧹|метла
book=b oo:oo_u k|📚|книга
look=l oo:oo_u k|👀|смотреть
cook=c oo:oo_u k|👨‍🍳|готовить
foot=f oo:oo_u t|🦶|ступня
wood=w oo:oo_u d|🪵|древесина
good=g oo:oo_u d|👍|хороший
hook=h oo:oo_u k|🪝|крючок""",
         sight="""door|🚪|дверь""",
         st=("A Day at the Zoo", "🦁", ["Look! It is the zoo!", "A seal swims in the pool.", "A man cooks good food.", "I read a book by the door.", "Then we go home. Good night, moon!"])),

    # ======================= МОДУЛЬ 4 =======================
    dict(m=4, title="ar", ph=["ar"],
         w="""car|🚗|машина
star|⭐|звезда
park|🌳|парк
farm|🚜|ферма
jar|🫙|банка
shark|🦈|акула
arm|💪|рука
dark|🌑|тёмный
cart|🛒|тележка
card|🃏|открытка, карта
barn|🏚️|амбар
scarf|🧣|шарф
garden=g ar d e n|🏡|сад
party=p ar t y:y_ee|🥳|вечеринка""",
         sight="""heart|❤️|сердце""",
         st=("The Farm", "🚜", ["We drive the car to a farm.", "A big barn is in the park.", "It gets dark.", "We see a star in the sky.", "It is the start of a party!"])),

    dict(m=4, title="or, ore", ph=["or", "ore"],
         w="""fork|🍴|вилка
horse=h or s (e)|🐴|лошадь
corn|🌽|кукуруза
storm|⛈️|шторм
north|🧭|север
sport|⚽|спорт
short|📏|короткий
born|👶|родился
horn|📯|рог; гудок
more|➕|больше
store|🏬|магазин
shore|🏖️|берег
snore|😴|храпеть
score|🏅|счёт""",
         sight="""four|4️⃣|четыре""",
         st=("A Storm", "⛈️", ["A storm is on the shore.", "The horse runs to the barn.", "Four pigs snore in the corn.", "No more storm! It is short."])),

    dict(m=4, title="er, ir, ur", ph=["er", "ir", "ur"],
         w="""her|👩|её, ей
fern|🌿|папоротник
sister=s i s t er|👧|сестра
letter=l e t t er|✉️|письмо; буква
bird|🐦|птица
girl|👧|девочка
shirt|👕|рубашка
first|🥇|первый
skirt|👗|юбка
burn|🔥|гореть
turn|↩️|поворачивать
nurse=n ur s (e)|👩‍⚕️|медсестра
hurt|🤕|болеть, ранить
church|⛪|церковь""",
         sight="""work|💼|работать""",
         st=("A Bird", "🐦", ["A girl and her sister sit on the grass.", "A bird lands on her skirt.", "The bird is hurt.", "The girls take it to a nurse.", "First, the nurse turns the bird."])),

    dict(m=4, title="ou, ow", ph=["ou", "ow_ou"],
         w="""out|🚪|наружу
house=h ou s (e)|🏠|дом
mouse=m ou s (e)|🐭|мышь
cloud|☁️|облако
mouth|👄|рот
round|⚪|круглый
shout|📢|кричать
ground|🟫|земля
cow=c ow:ow_ou|🐄|корова
owl=ow:ow_ou l|🦉|сова
town=t ow:ow_ou n|🏘️|город
clown=cl ow:ow_ou n|🤡|клоун
crown=cr ow:ow_ou n|👑|корона
down=d ow:ow_ou n|⬇️|вниз
flower=fl ow:ow_ou er|🌸|цветок""",
         sight="""our|🏠|наш""",
         st=("The Mouse and the Owl", "🦉", ["A mouse is out of the house.", "An owl sits on a cloud? No, on a tower!", "The owl looks down at the ground.", "The mouse runs to a flower.", "Shout out: run, mouse, run!"])),

    dict(m=4, title="oi, oy", ph=["oi", "oy"],
         w="""coin|🪙|монета
oil|🛢️|масло
soil|🌱|почва
point|👉|точка; указывать
boil|♨️|кипеть
join|🤝|присоединиться
noise=n oi s:s_z (e)|🔊|шум
boy|👦|мальчик
toy|🧸|игрушка
joy|😊|радость
enjoy=e n j oy|🥰|наслаждаться
Roy|👦|Рой (имя)""",
         sight="""because||потому что""",
         st=("Roy's Toy", "🧸", ["Roy is a boy with a coin.", "He gets a toy at the store.", "The toy makes a lot of noise!", "Roy is happy because he enjoys it."])),

    dict(m=4, title="air, are", ph=["air", "are"],
         w="""air|🌬️|воздух
hair|💇|волосы
chair|🪑|стул
fair|🎡|ярмарка
pair|👟|пара
stairs=st air s:s_z|🪜|лестница
care|🤲|забота
share|🤝|делиться
scare|😱|пугать
square=s qu are|🟥|квадрат
hare|🐇|заяц
spare|🔧|запасной""",
         sight="""bear|🐻|медведь""",
         st=("At the Fair", "🎡", ["We go to the fair.", "A hare sits on a chair.", "A bear has a pair of boots!", "Do not scare the hare, bear.", "We share a big square cake."])),

    dict(m=4, title="ear, eer", ph=["ear", "eer"],
         w="""ear|👂|ухо
near|📍|близко
hear|👂|слышать
clear|💎|ясный
fear|😨|страх
beard|🧔|борода
year|📅|год
tear|💧|слеза
deer|🦌|олень
cheer|📣|подбадривать
steer|🛞|рулить""",
         sight="""pear|🍐|груша""",
         st=("The Deer", "🦌", ["Can you hear that?", "A deer is near the tree.", "Its ears go up.", "Do not fear, deer!", "We cheer and it runs off."])),

    dict(m=4, title="aw, au", ph=["aw", "au"],
         w="""saw|🪚|пила; видел
paw|🐾|лапа
claw|🦞|коготь
draw|✏️|рисовать
straw|🥤|соломинка
yawn|🥱|зевать
lawn|🌱|газон
crawl|🐛|ползать
dawn|🌅|рассвет
launch|🚀|запуск
August=au g u s t|📅|август
haul|🚛|тащить""",
         sight="""caught|🎣|поймал""",
         st=("At Dawn", "🌅", ["At dawn the cat yawns.", "It crawls on the lawn.", "It saw a bird and lifts a paw.", "The bird flew off. The cat caught no bird!"])),

    dict(m=4, title="all", ph=["all"],
         w="""ball|⚽|мяч
tall|🦒|высокий
wall|🧱|стена
call|📞|звать, звонить
fall|🍂|падать; осень
hall|🏛️|зал
mall|🏬|торговый центр
small|🐭|маленький
stall|🏪|ларёк""",
         sight="""walk|🚶|гулять
talk|💬|говорить""",
         st=("The Ball", "⚽", ["Bob kicks a ball at the wall.", "The ball falls in the hall.", "A tall man calls: Bob!", "Bob and the man talk and walk to the park."])),

    dict(m=4, title="мягкие c и g, dge", ph=["c_s", "g_j", "dge"],
         w="""ice=i:i_e c:c_s (e)|🧊|лёд
rice=r i:i_e c:c_s (e)|🍚|рис
mice=m i:i_e c:c_s (e)|🐭|мыши
face=f a:a_e c:c_s (e)|😊|лицо
city=c:c_s i t y:y_ee|🏙️|город
pencil=p e n c:c_s i l|✏️|карандаш
dance=d a n c:c_s (e)|💃|танцевать
gem=g:g_j e m|💎|драгоценный камень
page=p a:a_e g:g_j (e)|📄|страница
cage=c a:a_e g:g_j (e)|🦜|клетка
orange=or a n g:g_j (e)|🍊|апельсин
bridge|🌉|мост
badge|📛|значок
hedge|🌳|живая изгородь
fudge|🍫|помадка""",
         sight="""giraffe|🦒|жираф""",
         st=("Mice in the City", "🐭", ["Three mice are in the city.", "They dance on a bridge.", "One mouse has an orange and rice.", "A giraffe looks over the hedge with a big face."])),

    dict(m=4, title="wr, kn, mb — немые буквы", ph=["wr", "kn", "mb"],
         w="""write=wr i:i_e t (e)|✍️|писать
wrap|🎁|заворачивать
wrong=wr o ng|❌|неправильный
wrist|⌚|запястье
knee=kn ee|🦵|колено
knot|🪢|узел
knock|🚪|стучать
knife=kn i:i_e f (e)|🔪|нож
know=kn ow|🧠|знать
lamb|🐑|ягнёнок
thumb|👍|большой палец
climb=cl i:i_e mb|🧗|лазать
comb=c o:o_e mb|🪮|расчёска""",
         sight="""answer|💬|ответ""",
         st=("Knock, Knock!", "🚪", ["Knock, knock! Who is at the door?", "It is a lamb with a bag.", "The lamb can write a note.", "I know the answer: it is a gift!", "We unwrap the knot with a thumb."])),

    # ======================= МОДУЛЬ 5 =======================
    dict(m=5, title="-le", ph=["le"],
         w="""apple=a p p le|🍎|яблоко
table=t a:a_e b le|🍽️|стол
bottle=b o t t le|🍼|бутылка
candle=c a n d le|🕯️|свеча
little=l i t t le|🤏|маленький
puzzle=p u zz le|🧩|пазл
bubble=b u b b le|🫧|пузырь
turtle=t ur t le|🐢|черепаха
purple=p ur p le|🟣|фиолетовый
jungle=j u ng le|🌴|джунгли
castle=c a s (t) le|🏰|замок
circle=c:c_s ir c le|⭕|круг
giggle=g i g g le|😆|хихикать""",
         sight="""whole||целый""",
         st=("The Purple Castle", "🏰", ["A little turtle is in a purple castle.", "On the table is an apple and a candle.", "The turtle blows bubbles.", "It giggles and plays with a puzzle."])),

    dict(m=5, title="-tion, -sion", ph=["tion", "sion"],
         w="""station=st a:a_e tion|🚉|станция
action=a c tion|🎬|действие
nation=n a:a_e tion|🏳️|нация
potion=p o:o_e tion|🧪|зелье
lotion=l o:o_e tion|🧴|лосьон
fraction=fr a c tion|➗|дробь
vision=v i sion|👁️|зрение
television=t e l e v i sion|📺|телевизор
division=d i v i sion|➗|деление
explosion=e x pl o:o_e sion|💥|взрыв""",
         sight="""question|❓|вопрос""",
         st=("The Potion", "🧪", ["A wizard has a pink potion.", "He mixes it at the station.", "Bang! An explosion!", "Now the wizard has a question: what went wrong?"])),

    dict(m=5, title="ea = «э»", ph=["ea_e"],
         w="""head=h ea:ea_e d|🧠|голова
bread=br ea:ea_e d|🍞|хлеб
heavy=h ea:ea_e v y:y_ee|🏋️|тяжёлый
feather=f ea:ea_e th:th_v er|🪶|перо
weather=w ea:ea_e th:th_v er|🌦️|погода
breakfast=br ea:ea_e k f a st|🥞|завтрак
sweater=sw ea:ea_e t er|🧶|свитер
ready=r ea:ea_e d y:y_ee|✅|готов
thread=th r ea:ea_e d|🧵|нитка
spread=sp r ea:ea_e d|🧈|намазывать
instead=i n st ea:ea_e d|🔄|вместо""",
         sight="""great|🌟|отличный""",
         st=("Breakfast", "🥞", ["The weather is cold.", "I put on my red sweater.", "Mum spreads jam on the bread.", "Breakfast is ready. It is great!"])),

    dict(m=5, title="o = «а»", ph=["o_u"],
         w="""mother=m o:o_u th:th_v er|👩|мама
brother=br o:o_u th:th_v er|👦|брат
son=s o:o_u n|👦|сын
love=l o:o_u v (e)|❤️|любить
glove=gl o:o_u v (e)|🧤|перчатка
dove=d o:o_u v (e)|🕊️|голубь
oven=o:o_u v e n|♨️|духовка
month=m o:o_u n th|📅|месяц
front=fr o:o_u nt|⬆️|перед
won=w o:o_u n|🏆|выиграл
other=o:o_u th:th_v er|🔀|другой
nothing=n o:o_u th ing|🫙|ничего""",
         sight="""Monday|📅|понедельник""",
         st=("My Brother", "👦", ["My mother has two sons.", "My brother and I love to bake.", "We put a cake in the oven.", "My brother won a glove in a game.", "Nothing is better than my brother!"])),

    dict(m=5, title="ey", ph=["ey"],
         w="""key=k ey|🔑|ключ
monkey=m o:o_u n k ey|🐒|обезьяна
donkey=d o n k ey|🫏|осёл
money=m o:o_u n ey|💰|деньги
honey=h o:o_u n ey|🍯|мёд
turkey=t ur k ey|🦃|индейка
valley=v a ll ey|🏞️|долина
chimney=ch i m n ey|🏭|дымовая труба
hockey=h o ck ey|🏒|хоккей""",
         sight="""eye|👁️|глаз""",
         st=("The Monkey and the Key", "🐒", ["A monkey is in the valley.", "It has a key and some money.", "The monkey gets honey from a donkey.", "Then it plays hockey with a turkey!"])),

    dict(m=5, title="wa = «во»", ph=["wa"],
         w="""water=wa t er|💧|вода
want=wa nt|🙏|хотеть
wash=wa sh|🧼|мыть
watch=wa tch|⌚|часы; смотреть
wasp=wa s p|🐝|оса
swan=s wa n|🦢|лебедь
swap=s wa p|🔄|обменять
wallet=wa ll e t|👛|кошелёк
wand=wa nd|🪄|волшебная палочка
waffle=wa ff le|🧇|вафля""",
         sight="""warm|🌡️|тёплый""",
         st=("The Swan", "🦢", ["A white swan swims in the warm water.", "A wasp lands on its wing.", "The swan wants to wash it off.", "We watch and eat a waffle."])),

    dict(m=5, title="-ture", ph=["ture"],
         w="""picture=p i c ture|🖼️|картина
nature=n a:a_e ture|🌿|природа
adventure=a d v e n ture|🗺️|приключение
mixture=m i x ture|🥣|смесь
future=f u:u_e ture|🔮|будущее
creature=cr ea ture|👾|существо
capture=c a p ture|🎯|поймать
furniture=f ur n i ture|🛋️|мебель
sculpture=sc u l p ture|🗿|скульптура""",
         sight="""beautiful|🌸|красивый""",
         st=("An Adventure", "🗺️", ["Let us go on an adventure in nature!", "I see a beautiful creature.", "I take a picture of it.", "It is a little green frog!"])),

    dict(m=5, title="ould, ought, aught", ph=["ould", "ought", "aught"],
         w="""could|🤔|мог
would|🙋|бы (хотел бы)
should|☝️|следует
bought=b ought|🛍️|купил
brought=br ought|🎁|принёс
thought=th ought|💭|думал
fought=f ought|🥊|сражался
caught=c aught|🎣|поймал
taught=t aught|👩‍🏫|учил
daughter=d aught er|👧|дочь
naughty=n aught y:y_ee|😈|непослушный""",
         sight="""through||через, сквозь""",
         st=("The Naughty Cat", "🐱", ["Mum bought a fish.", "The naughty cat caught it!", "Mum thought: what should I do?", "Her daughter brought a new fish.", "Could the cat be good? It would try."])),

    dict(m=5, title="-ve, -ies", ph=["ve", "ies"],
         w="""have=h a ve|🤲|иметь
give=g i ve|🎁|давать
live=l i ve|🏡|жить
olive=o l i ve|🫒|оливка
sleeve=sl ee ve|👕|рукав
above=a b o:o_u ve|⬆️|над
puppies=p u p p ies|🐶|щенки
cities=c:c_s i t ies|🏙️|города
bunnies=b u n n ies|🐰|кролики
stories=st or ies|📚|истории
berries=b e r r ies|🫐|ягоды
cherries=ch e r r ies|🍒|вишни
families=f a m i l ies|👨‍👩‍👧|семьи""",
         sight="""ocean|🌊|океан""",
         st=("Puppies and Bunnies", "🐶", ["Six puppies live above the shop.", "They have two bunny friends.", "The bunnies give them berries and cherries.", "At night we read them stories."])),

    dict(m=5, title="Финал: я умею читать!", ph=[],
         w="""cat|🐱|кошка
fish|🐟|рыба
frog|🐸|лягушка
cake=c a:a_e k (e)|🎂|торт
bike=b i:i_e k (e)|🚲|велосипед
train|🚂|поезд
tree|🌳|дерево
boat|⛵|лодка
night|🌙|ночь
moon|🌙|луна
star|⭐|звезда
horse=h or s (e)|🐴|лошадь
bird|🐦|птица
house=h ou s (e)|🏠|дом
coin|🪙|монета
chair|🪑|стул
ball|⚽|мяч
apple=a p p le|🍎|яблоко
picture=p i c ture|🖼️|картина
water=wa t er|💧|вода""",
         sight="""goodbye|👋|до свидания
everybody|👥|все""",
         st=("I Can Read!", "🏆", ["I can read a book!", "I can read about a cat, a fish and a frog.", "I can read about a star, the moon and the night.", "Reading is fun.", "Goodbye, everybody! See you in the next story!"])),
]
