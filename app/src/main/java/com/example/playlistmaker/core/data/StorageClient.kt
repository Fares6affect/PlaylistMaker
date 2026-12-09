package com.example.playlistmaker.core.data

interface StorageClient<T> {
    fun storeData(data:T)
    fun getData():T?
}