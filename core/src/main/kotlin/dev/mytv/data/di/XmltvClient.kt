package dev.mytv.data.di

import javax.inject.Qualifier

/** Qualifie le client OkHttp sans timeout global, réservé au téléchargement du guide XMLTV. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class XmltvClient
