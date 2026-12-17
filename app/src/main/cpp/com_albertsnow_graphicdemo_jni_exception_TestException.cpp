//
// Created by Apple on 2019-09-26.
//
#include "com_albertsnow_graphicdemo_jni_exception_TestException.h"

#include <jni.h>
#include <android/log.h>
#include <dirent.h>
#include <errno.h>
#include <pthread.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/syscall.h>
#include <unistd.h>

#define TAG "TestException"
#define LOGE(...) __android_log_print(ANDROID_LOG_INFO,TAG ,__VA_ARGS__)


extern "C" JNIEXPORT void JNICALL Java_com_albertsnow_graphicdemo_jni_exception_TestException_testException (
        JNIEnv *env, jobject thisObj, jstring msg) {
    jclass cls = env->GetObjectClass(thisObj);

    jmethodID  jmethodId = env->GetMethodID(cls, "makeException", "()V");

    LOGE("start method call 1");
    env->CallVoidMethod(thisObj, jmethodId);
    LOGE("end method call");

    if (env->ExceptionCheck()) {
        LOGE("Exception occur.");
        env->ExceptionDescribe();
        env->ExceptionClear();

        // 抛出我们自己的异常处理
        jclass newExcCls;
        newExcCls = env->FindClass("java/lang/Exception");
        if (newExcCls == NULL) {
            return;
        }
        env->ThrowNew(newExcCls, "throw from C Code.");
    }

}

static pid_t gSignalCatcherTid = 0;
static volatile sig_atomic_t gSigquitReceived = 0;
static bool gAnrListening = false;

static pid_t findSignalCatcherTid() {
    DIR *dir = opendir("/proc/self/task");
    if (dir == nullptr) {
        LOGE("opendir /proc/self/task failed: %d", errno);
        return 0;
    }

    pid_t found = 0;
    struct dirent *entry;
    while ((entry = readdir(dir)) != nullptr) {
        if (entry->d_name[0] == '.') {
            continue;
        }
        char path[64];
        snprintf(path, sizeof(path), "/proc/self/task/%s/comm", entry->d_name);
        FILE *fp = fopen(path, "r");
        if (fp == nullptr) {
            continue;
        }
        char comm[32];
        if (fgets(comm, sizeof(comm), fp) != nullptr) {
            size_t len = strlen(comm);
            if (len > 0 && comm[len - 1] == '\n') {
                comm[len - 1] = '\0';
            }
            if (strcmp(comm, "Signal Catcher") == 0) {
                found = static_cast<pid_t>(atoi(entry->d_name));
            }
        }
        fclose(fp);
        if (found > 0) {
            break;
        }
    }
    closedir(dir);
    return found;
}

static void sigquitHandler(int sig) {
    (void) sig;
    gSigquitReceived = 1;
    pid_t tid = gSignalCatcherTid;
    if (tid > 0) {
        syscall(SYS_tgkill, getpid(), tid, SIGQUIT);
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_albertsnow_graphicdemo_jni_exception_TestException_catchANR(
        JNIEnv *env, jobject thiz) {
    (void) env;
    (void) thiz;
    if (gAnrListening) {
        return;
    }

    gSignalCatcherTid = findSignalCatcherTid();
    if (gSignalCatcherTid <= 0) {
        LOGE("Signal Catcher not found, SIGQUIT forward is not installed");
    } else {
        LOGE("Signal Catcher tid=%d", gSignalCatcherTid);
    }

    struct sigaction sa;
    memset(&sa, 0, sizeof(sa));
    sa.sa_handler = sigquitHandler;
    sigemptyset(&sa.sa_mask);
    sa.sa_flags = SA_RESTART;
    if (sigaction(SIGQUIT, &sa, nullptr) != 0) {
        LOGE("sigaction SIGQUIT failed: %d", errno);
        return;
    }

    sigset_t mask;
    sigemptyset(&mask);
    sigaddset(&mask, SIGQUIT);
    pthread_sigmask(SIG_UNBLOCK, &mask, nullptr);

    gAnrListening = true;
    LOGE("ANR sigaction listener started, received=%d", gSigquitReceived);
}