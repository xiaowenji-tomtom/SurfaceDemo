package com.tomtom.surfacedemo;

// AIDL interface for touch event communication
interface ITouchEventService {
    void sendTouchEvent(
        int action,
        long eventTime,
        long downTime,
        in float[] xCoords,
        in float[] yCoords,
        in int[] pointerIds,
        int pointerCount
    );
}
