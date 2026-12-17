import turtle
s = turtle.Screen()
s.bgcolor("#0F172A")
s.tracer(0)
t = turtle.Turtle()
t.hideturtle()
t.pensize(2)
t.color("#38BDF8", "#1E3A8A")
def koch(length, depth):
    if depth == 0:
        t.fd(length)
        return
    koch(length / 3.0, depth - 1)
    t.lt(60)
    koch(length / 3.0, depth - 1)
    t.rt(120)
    koch(length / 3.0, depth - 1)
    t.lt(60)
    koch(length / 3.0, depth - 1)
t.penup()
t.goto(-150, 90)
t.pendown()
t.begin_fill()
for _ in range(3):
    koch(300, 4)
    t.rt(120)
t.end_fill()
s.update()
print("TURTLE_05_KOCH_OK")
