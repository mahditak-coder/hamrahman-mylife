#!/usr/bin/env python3
"""ت تست واقعی مهاجرت ۱→۲: ایجاد شِمای قدیم، درج داده، اجرای مهاجرت، بررسی حفظ	data."""
import os, re, sqlite3, sys, tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
src = open(os.path.join(ROOT, "java", "com", "hamrahman", "mylife", "core", "Db.java"),
           encoding="utf-8").read()
statements = re.findall(r'db\.execSQL\("([^"]+)"\);', src)
v1 = [s for s in statements if s.startswith("CREATE TABLE ") and "IF NOT EXISTS" not in s]
v2 = [s for s in statements if "IF NOT EXISTS" in s]
alters = re.findall(r'addColumn\(db, "([^"]+)", "([^"]+)"\)', src)
PASS = FAIL = 0

def ok(name, cond, extra=""):
    global PASS, FAIL
    if cond: PASS += 1; print("PASS  " + name + (" — " + extra if extra else ""))
    else: FAIL += 1; print("FAIL  " + name + (" — " + extra if extra else ""))

path = os.path.join(tempfile.gettempdir(), "hamrahman_migration_test.db")
if os.path.exists(path): os.remove(path)
con = sqlite3.connect(path)
for s in v1: con.execute(s)
con.execute("INSERT INTO tasks(title,priority,created_at) VALUES('کار قدیمی',2,1000)")
con.execute("INSERT INTO habits(name,created_at) VALUES('عادت قدیمی',1000)")
con.execute("INSERT INTO notes(title,body,created_at,updated_at) VALUES('یادداشت قدیمی','متن',1000,1000)")
con.execute("INSERT INTO goals(title,created_at) VALUES('هدف قدیمی',1000)")
con.commit()
ok("v1 schema created", len(v1) >= 9, str(len(v1)) + " tables")
for s in v2: con.execute(s)
for table, definition in alters:
    try: con.execute("ALTER TABLE %s ADD COLUMN %s" % (table, definition))
    except sqlite3.OperationalError: pass
con.commit()

ok("v2 tables created", len(v2) >= 8, str(len(v2)) + " tables/indexes")
ok("old task preserved", con.execute("SELECT title FROM tasks").fetchone()[0] == "کار قدیمی")
ok("old habit preserved", con.execute("SELECT name FROM habits").fetchone()[0] == "عادت قدیمی")
ok("old note preserved", con.execute("SELECT title FROM notes").fetchone()[0] == "یادداشت قدیمی")
ok("old goal preserved", con.execute("SELECT title FROM goals").fetchone()[0] == "هدف قدیمی")
cols = [r[1] for r in con.execute("PRAGMA table_info(habits)").fetchall()]
ok("habit columns added", "paused_until" in cols and "ease" in cols)
gcols = [r[1] for r in con.execute("PRAGMA table_info(goals)").fetchall()]
ok("goal column added", "paused" in gcols)
con.execute("INSERT INTO inbox_items(kind,title,created_at,updated_at) VALUES('idea','ایده تست',1,1)")
con.execute("INSERT INTO focus_sessions(start_at,duration_sec,created_at) VALUES(1,1500,1)")
con.execute("INSERT INTO finance_tx(type,amount_cents,category,created_at) VALUES('expense',15000,'غذا',1)")
con.commit()
ok("inbox writable", con.execute("SELECT COUNT(*) FROM inbox_items").fetchone()[0] == 1)
ok("focus writable", con.execute("SELECT SUM(duration_sec) FROM focus_sessions").fetchone()[0] == 1500)
ok("finance writable", con.execute("SELECT SUM(amount_cents) FROM finance_tx").fetchone()[0] == 15000)
con.close()
print("\nMIGRATION TESTS: PASS=%d FAIL=%d" % (PASS, FAIL))
sys.exit(1 if FAIL else 0)
