-- SuperCode IDE — Lua 5.4 Metatables OOP & <close> Resource Guard
-- Docs: https://supercode-ide.github.io/lua-ide.html

local Vec2 = {}
Vec2.__index = Vec2

function Vec2.new(x, y)
    return setmetatable({ x = x or 0, y = y or 0 }, Vec2)
end

function Vec2:__add(other)
    return Vec2.new(self.x + other.x, self.y + other.y)
end

function Vec2:length()
    return math.sqrt(self.x * self.x + self.y * self.y)
end

function Vec2:__tostring()
    return string.format("Vec2(%.2f, %.2f)", self.x, self.y)
end

local function scoped_timer(label)
    local start = os.clock()
    return setmetatable({}, {
        __close = function()
            local ms = (os.clock() - start) * 1000.0
            print(string.format("[Lua 5.4 <close>] %s finished in %.3f ms", label, ms))
        end
    })
end

do
    local _ <close> = scoped_timer("vector-ops")
    local a = Vec2.new(3, 4)
    local b = Vec2.new(6, 8)
    local c = a + b
    print("a =", a, "| b =", b, "| a + b =", c)
    print(string.format("|a + b| = %.2f", c:length()))
end
