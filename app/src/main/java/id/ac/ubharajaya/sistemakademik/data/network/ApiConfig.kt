package id.ac.ubharajaya.sistemakademik.data.network

object ApiConfig {
    // Endpoint N8n - mudah diubah dari sini
    const val N8N_WEBHOOK_URL = "https://n8n.lab.ubharajaya.ac.id/webhook/23c6993d-1792-48fb-ad1c-ffc78a3e6254"

    // Untuk testing, uncomment baris di bawah
    // const val N8N_WEBHOOK_URL = "https://n8n.lab.ubharajaya.ac.id/webhook-test/23c6993d-1792-48fb-ad1c-ffc78a3e6254"

    // Timeout settings
    const val CONNECTION_TIMEOUT = 30000 // 30 detik
    const val READ_TIMEOUT = 30000 // 30 detik
}

