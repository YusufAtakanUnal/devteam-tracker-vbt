package com.teamtracker.vbt.model;

// Dosyanın türü, MIME'a göre otomatik belirlenir.
// IMAGE: görsel/ekran görüntüsü (image/*). DOCUMENT: pdf/office/metin. OTHER: diğerleri.
public enum AttachmentKind {
    IMAGE,
    DOCUMENT,
    OTHER
}
