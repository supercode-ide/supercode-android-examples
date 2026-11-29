/*
 * SuperCode IDE — C17 Pointer & Fixed-Capacity Ring Buffer Lab
 * Compile offline: clang -std=c17 -O2 -Wall c17_pointer_ringbuffer.c -o ringbuf
 * Docs: https://supercode-ide.github.io/c-compiler.html
 */
#include <stdbool.h>
#include <stdint.h>
#include <stdio.h>

#define RING_CAP 8

typedef struct {
    int32_t data[RING_CAP];
    size_t head;
    size_t tail;
    size_t count;
} RingBuffer;

static void rb_init(RingBuffer *rb) {
    rb->head = 0;
    rb->tail = 0;
    rb->count = 0;
}

static bool rb_push(RingBuffer *rb, int32_t value) {
    if (rb->count == RING_CAP) return false;
    rb->data[rb->tail] = value;
    rb->tail = (rb->tail + 1) % RING_CAP;
    rb->count++;
    return true;
}

static bool rb_pop(RingBuffer *rb, int32_t *out) {
    if (rb->count == 0) return false;
    *out = rb->data[rb->head];
    rb->head = (rb->head + 1) % RING_CAP;
    rb->count--;
    return true;
}

int main(void) {
    RingBuffer rb;
    rb_init(&rb);

    for (int32_t v = 10; v <= 50; v += 10) {
        rb_push(&rb, v);
    }

    int32_t out = 0;
    printf("Draining C17 ring buffer (%zu items):\n", rb.count);
    while (rb_pop(&rb, &out)) {
        printf("  pop -> %d\n", out);
    }
    return 0;
}
