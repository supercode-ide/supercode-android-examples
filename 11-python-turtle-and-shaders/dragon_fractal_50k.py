import turtle
s = turtle.Screen()
s.bgcolor("#0B1020")
s.tracer(0)
t = turtle.Turtle()
t.hideturtle()
t.speed(0)
t.pensize(1.2)
# Order 14 Dragon Curve = 16,384 segments (fast progressive vector coalescing torture test!)
turns = []
for _ in range(14):
    turns = turns + [1] + [-x for x in reversed(turns)]
t.penup()
t.goto(-80, 40)
t.pendown()
palette = ["#38BDF8", "#818CF8", "#C084FC", "#F472B6"]
seg = 2.6
total = len(turns) + 1
for i, turn in enumerate(turns):
    if i % 4096 == 0:
        t.pencolor(palette[(i // 4096) % len(palette)])
    t.fd(seg)
    if turn > 0:
        t.lt(90)
    else:
        t.rt(90)
t.fd(seg)
s.update()
print(f"TURTLE_04_DRAGON_OK segments={total}")
