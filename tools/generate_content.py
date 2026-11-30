# -*- coding: utf-8 -*-
"""
Генератор JSON-контента курса.

Запуск (из корня проекта):
    python3 tools/generate_content.py

Что делает:
  1. Берёт данные из content_phonics.py, content_lessons.py, content_tales.py.
  2. Делит слова на части по изученным к этому уроку графемам (самое длинное совпадение).
  3. Проверяет, что в словах урока нет ещё не изученных звуков, и печатает замечания.
  4. Создаёт задания к каждому уроку (детерминированно — одинаково при каждом запуске).
  5. Пишет app/src/main/assets/course/*.json.

Править курс можно двумя способами: менять эти .py и перегенерировать,
либо править JSON напрямую (или класть свои JSON через «Импорт» в приложении).
"""
import json
import os
import random
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from content_phonics import MODULES, PHONICS, ALPHABET  # noqa: E402
from content_lessons import LESSONS  # noqa: E402
from content_tales import TALES  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "assets", "course")

PH = {p[0]: p for p in PHONICS}
# Фониксы, которые никогда не подставляются автоматически (только явно в разбивке)
MANUAL_ONLY = {"s_z", "es", "ed", "wa", "ea_e", "o_u", "y_i", "y_ee", "oo_u", "ow_ou", "th_v", "c_s", "g_j"}
# Графемы, которые автоматически распознаются только в конце слова
FINAL_ONLY = {"le", "ve", "ies", "ey"}
LETTERS = set("abcdefghijklmnopqrstuvwxyz")

# Слова с «абстрактными» эмодзи (действия, признаки, служебные) — их не загадываем картинкой:
# ребёнок не сможет однозначно узнать «make» по 🔨. В списках слов эмодзи у них остаются.
NOT_PICTURE = set("""
at pat sap taps pats past spat tip it in an snip spin kit pick tick pack kick hit hip step peck mad and drip
on not got dot dig top hot run hug up fun fit win wet wind wag jog zip zap zigzag yes yum mix fix next off puff
quick quiz quack well kiss buzz fizz wish shut splash flash crash rich much chop catch fetch thin thick thud this
that them then with math bang think long drink when which whiff whip glad flat flip clap slip plan cross drop fresh
grin grab press print trip trick skip skid smell smash snap spot spell swift swept scan scab end bend send hunt bump
melt left soft lift jumped landed kicked melted rested filled jumping running singing camping make take safe name
shape time hide bite ride line hope joke note use these theme cute rule say stay play day gray eat read sleep show
grow slow float lie cried fried right fight high bright sigh might flight cry dry try why spy happy funny sunny true
clue new few chew grew flew drew crew look good cook dark short born more score snore north her first turn burn
hurt out round shout down join joy point boil enjoy care share scare spare fair pair near hear clear fear cheer
steer year tear draw yawn crawl dawn haul call fall tall small dance write wrong know wrap knock action nation
vision division fraction ready heavy instead spread love won other front nothing month want wash swap nature future
adventure mixture capture could would should bought brought thought fought caught taught naughty have give live
above kind tap nap sick hand sun stop jump grass cut sit swim swing sing pink black red green blue yellow white
purple orange pine past drum print graph
""".split())

warnings = []


def warn(msg):
    warnings.append(msg)


def auto_parts(word, known_ids):
    """Жадное деление слова на известные графемы (самые длинные — первыми)."""
    graphemes = sorted(
        {PH[i][1] for i in known_ids if i not in MANUAL_ONLY and "_" not in PH[i][1] and PH[i][0] == PH[i][1]},
        key=len, reverse=True)
    w = word.lower()
    parts, pos = [], 0
    while pos < len(w):
        for g in graphemes:
            if w.startswith(g, pos):
                if g in FINAL_ONLY and pos + len(g) != len(w):
                    continue
                parts.append(word[pos:pos + len(g)])
                pos += len(g)
                break
        else:
            ch = w[pos]
            if ch in LETTERS:
                return None  # буква ещё не изучена
            parts.append(word[pos])  # дефис и т.п.
            pos += 1
    return parts


def parse_entry(line, known_ids, lesson_no, sight=False):
    line = line.strip()
    if not line:
        return None
    fields = line.split("|")
    while len(fields) < 3:
        fields.append("")
    head, emoji, ru = fields[0].strip(), fields[1].strip(), fields[2].strip()
    if sight:
        return {"text": head, "emoji": emoji, "ru": ru}
    if "=" in head:
        text, spec = head.split("=", 1)
        parts = spec.split()
        # проверка: части складываются в слово и все фониксы известны
        joined = "".join(p.strip("()").split(":")[0] for p in parts)
        if joined.lower() != text.lower():
            warn(f"L{lesson_no:02d} {text}: части {parts} не совпадают со словом")
        for p in parts:
            if p.startswith("("):
                continue
            pid = p.split(":")[1] if ":" in p else p.lower()
            if pid not in PH:
                warn(f"L{lesson_no:02d} {text}: неизвестный фоникс '{pid}'")
            elif pid not in known_ids:
                warn(f"L{lesson_no:02d} {text}: фоникс '{pid}' ещё не изучен")
    else:
        text = head
        parts = auto_parts(text, known_ids)
        if parts is None:
            warn(f"L{lesson_no:02d} {text}: есть не изученные буквы")
            parts = list(text)
        # подозрение на «волшебную e» без явной разбивки
        if len(parts) >= 3 and parts[-1] == "e" and parts[-3].lower() in "aeiou" and parts[-2].lower() not in "aeiou":
            warn(f"L{lesson_no:02d} {text}: похоже на split digraph — задайте разбивку явно")
    return {"text": text, "parts": parts, "emoji": emoji, "ru": ru}


def clean(token):
    return re.sub(r"^[^\w']+|[^\w']+$", "", token).strip("'").lower()


def make_tasks(lesson, all_pictured, known_phonic_ids, rnd):
    tasks = []
    words = lesson["words"]
    pictured = [w for w in words if w["emoji"] and w["text"].lower() not in NOT_PICTURE]
    pool = {}
    for w in pictured + all_pictured:
        pool.setdefault(w["emoji"], w)
    pool = list(pool.values())

    def pic_options(target):
        others = [w for w in pool if w["text"] != target["text"] and w["emoji"] != target["emoji"]]
        rnd.shuffle(others)
        opts = [w["text"] for w in others[:2]] + [target["text"]]
        rnd.shuffle(opts)
        return opts

    shuffled = pictured[:]
    rnd.shuffle(shuffled)
    for w in shuffled[:2]:
        tasks.append({"type": "listen_pick_picture", "target": w["text"], "options": pic_options(w)})
    for w in shuffled[2:4] or shuffled[:2]:
        tasks.append({"type": "read_pick_picture", "target": w["text"], "options": pic_options(w)})
    if len(words) >= 3:
        w = rnd.choice(words)
        others = [x["text"] for x in words if x["text"] != w["text"]]
        others.sort(key=lambda t: abs(len(t) - len(w["text"])))
        others = others[:5]
        rnd.shuffle(others)
        opts = others[:2] + [w["text"]]
        rnd.shuffle(opts)
        tasks.append({"type": "listen_pick_word", "target": w["text"], "options": opts})
    if lesson["phonics"]:
        pid = rnd.choice(lesson["phonics"])
        g = PH[pid][1]
        # отвлекающие варианты: другие буквы И другой звук (иначе c/ck/k неразличимы)
        cands = [i for i in known_phonic_ids if i != pid and PH[i][1] != g and PH[i][2] != PH[pid][2]]
        rnd.shuffle(cands)
        opts = cands[:2] + [pid]
        rnd.shuffle(opts)
        tasks.append({"type": "pick_sound", "target": pid, "options": opts})
    return tasks


def main():
    os.makedirs(OUT, exist_ok=True)
    known = []            # изученные фониксы (по порядку)
    vocab = set()         # изученные слова (для проверки историй)
    all_pictured = []
    modules_out = {m[0]: [] for m in MODULES}
    total_words, total_sight = 0, 0
    names = {"pat", "pip", "tim", "nat", "sam", "dad", "mum", "bob", "jim", "jen", "jill", "ben", "fred", "glen",
             "stan", "chad", "chip", "tom", "rex", "kate", "jake", "mike", "pete", "sue", "roy", "ralph", "gray"}

    for n, L in enumerate(LESSONS, start=1):
        rnd = random.Random(1000 + n)
        for pid in L["ph"]:
            if pid not in PH:
                warn(f"L{n:02d}: неизвестный фоникс {pid}")
            elif pid not in known:
                known.append(pid)
        words = [e for e in (parse_entry(x, known, n) for x in L["w"].strip().splitlines()) if e]
        sight = [e for e in (parse_entry(x, known, n, sight=True) for x in L.get("sight", "").strip().splitlines()) if e]
        total_words += len(words)
        total_sight += len(sight)
        vocab |= {w["text"].lower() for w in words + sight}

        # Проверка истории: слова не из словаря (для ручного просмотра)
        title, emoji, sentences = L["st"]
        unknown = []
        for s in sentences:
            for tok in s.split():
                c = clean(tok)
                if c and c not in vocab and c not in names and not c.isdigit():
                    unknown.append(c)
        if unknown:
            warn(f"L{n:02d} история: слова вне словаря: {sorted(set(unknown))}")

        lesson = {
            "id": f"L{n:02d}",
            "module": L["m"],
            "order": n,
            "title": L["title"],
            "phonics": L["ph"],
            "words": words,
            "sightWords": sight,
            "story": {"id": f"L{n:02d}-story", "title": title, "emoji": emoji, "sentences": sentences},
        }
        lesson["tasks"] = make_tasks(lesson, all_pictured, known, rnd)
        all_pictured += [w for w in words if w["emoji"] and w["text"].lower() not in NOT_PICTURE]
        modules_out[L["m"]].append(lesson)

    # ---------- запись файлов ----------
    def dump(name, obj):
        with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
            json.dump(obj, f, ensure_ascii=False, indent=1)

    dump("alphabet.json", {"alphabet": [
        {"letter": a[0], "name": a[1], "sound": a[2], "word": a[3], "emoji": a[4], "ru": a[5]} for a in ALPHABET]})
    dump("phonics.json", {"phonics": [
        {"id": p[0], "grapheme": p[1], "say": p[2], "hint": p[3], "emoji": p[4], "examples": p[5]} for p in PHONICS]})
    for num, title, emoji in MODULES:
        dump(f"module{num}.json", {
            "modules": [{"number": num, "title": title, "emoji": emoji}],
            "lessons": modules_out[num]})
    dump("tales.json", {"tales": [
        {"id": t[0], "title": t[1], "titleRu": t[2], "emoji": t[3],
         "sentences": [{"text": s, "ru": r} for s, r in t[4]]} for t in TALES]})

    # Пример одного урока — для документации
    with open(os.path.join(ROOT, "docs", "example-lesson.json"), "w", encoding="utf-8") as f:
        json.dump(modules_out[1][2], f, ensure_ascii=False, indent=2)

    uniq_words = {w["text"].lower() for m in modules_out.values() for l in m for w in l["words"] + l["sightWords"]}
    print(f"Уроков: {len(LESSONS)}, фониксов: {len(PHONICS)}, слов в уроках: {total_words} "
          f"(+{total_sight} sight), уникальных слов: {len(uniq_words)}, сказок: {len(TALES)}")
    if warnings:
        print(f"\nЗамечания ({len(warnings)}):")
        for w in warnings:
            print("  -", w)


if __name__ == "__main__":
    main()
