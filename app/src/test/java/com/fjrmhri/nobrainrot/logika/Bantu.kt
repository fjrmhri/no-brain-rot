package com.fjrmhri.nobrainrot.logika

import java.time.LocalDateTime
import java.time.ZoneId

val ZONA: ZoneId = ZoneId.of("Asia/Jakarta")

/** 2026-11-23 adalah Senin. */
fun waktu(hari: Int, jam: Int, menit: Int, detik: Int = 0): Long =
    LocalDateTime.of(2026, 11, hari, jam, menit, detik).atZone(ZONA).toInstant().toEpochMilli()

fun menit(jam: Int, m: Int) = jam * 60 + m
