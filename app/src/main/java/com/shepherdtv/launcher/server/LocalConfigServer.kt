package com.shepherdtv.launcher.server

import com.shepherdtv.launcher.data.LauncherSettings
import com.shepherdtv.launcher.data.SettingsRepository
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.cio.CIO
import io.ktor.server.engine.ApplicationEngine
import io.ktor.server.engine.embeddedServer
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.Inet4Address
import java.net.NetworkInterface

class LocalConfigServer(
    private val settingsRepository: SettingsRepository,
    private val port: Int = 8080
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var engine: ApplicationEngine? = null

    fun start() {
        if (engine != null) return
        engine = embeddedServer(CIO, port = port, host = "0.0.0.0") {
            routing {
                get("/") {
                    call.respondText(CONFIG_HTML, ContentType.Text.Html)
                }
                get("/api/settings") {
                    val current = settingsRepository.settingsFlow.first()
                    call.respondText(json.encodeToString(current), ContentType.Application.Json)
                }
                post("/api/settings") {
                    try {
                        val body = call.receiveText()
                        val incoming = json.decodeFromString<LauncherSettings>(body)
                        settingsRepository.update { incoming }
                        call.respondText("""{"ok":true}""", ContentType.Application.Json)
                    } catch (e: Exception) {
                        call.respondText(
                            """{"ok":false,"error":"Invalid settings payload"}""",
                            ContentType.Application.Json,
                            HttpStatusCode.BadRequest
                        )
                    }
                }
            }
        }.start(wait = false)
    }

    fun stop() {
        engine?.stop(500, 1000)
        engine = null
    }

    fun getLocalUrl(): String {
        val ip = findLocalIpv4() ?: "tv-ip"
        return "http://$ip:$port"
    }

    private fun findLocalIpv4(): String? {
        return try {
            NetworkInterface.getNetworkInterfaces()?.toList()
                ?.flatMap { it.inetAddresses.toList() }
                ?.firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
                ?.hostAddress
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private val CONFIG_HTML = """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width,initial-scale=1" />
              <title>Shepherd TV — Local Config</title>
              <style>
                :root { color-scheme: dark; --bg: #111318; --card: #1b1f29; --gold: #d4af6a; --text: #f3f1eb; --muted: #9aa2b1; }
                body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; background: var(--bg); color: var(--text); margin: 0; padding: 20px; }
                .wrap { max-width: 680px; margin: 0 auto; }
                h1 { font-family: Georgia, serif; color: var(--gold); margin: 0 0 6px; }
                p.sub { color: var(--muted); margin: 0 0 22px; font-size: 14px; }
                .card { background: var(--card); border-radius: 14px; padding: 18px; margin-bottom: 16px; border: 1px solid #293040; }
                h2 { font-size: 16px; margin: 0 0 12px; color: var(--gold); }
                label { display: block; font-size: 13px; color: var(--muted); margin: 10px 0 4px; }
                input, select, textarea { width: 100%; box-sizing: border-box; background: #111318; color: var(--text); border: 1px solid #323a4d; border-radius: 8px; padding: 10px; font-size: 14px; }
                textarea { min-height: 90px; resize: vertical; }
                .row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
                .check { display: flex; align-items: center; gap: 8px; margin-top: 10px; }
                .check input { width: auto; }
                button { width: 100%; background: var(--gold); color: #111318; border: 0; border-radius: 10px; padding: 14px; font-size: 16px; font-weight: 700; cursor: pointer; }
                #status { text-align: center; margin-top: 12px; font-size: 14px; color: #8fe3a2; min-height: 20px; }
              </style>
            </head>
            <body>
              <div class="wrap">
                <h1>Shepherd TV</h1>
                <p class="sub">Local Wi-Fi configuration — saved strictly on your TV.</p>

                <div class="card">
                  <h2>Appearance (CleanMyTV Themes)</h2>
                  <label>Ambient Theme</label>
                  <select id="visualTheme">
                    <option value="AURORA">Aurora (Deep Navy + Ambient Teal/Indigo)</option>
                    <option value="CINEMA">Cinema (True OLED Obsidian + Warm Spotlight)</option>
                    <option value="HEARTH">Hearth (Warm Espresso + Golden Glow)</option>
                    <option value="MIDNIGHT">Midnight (Deep Slate + Cool Moonlight)</option>
                  </select>
                </div>

                <div class="card">
                  <h2>PG / Family Mode Schedule</h2>
                  <div class="check"><input type="checkbox" id="pgScheduleEnabled" /><label for="pgScheduleEnabled" style="margin:0">Enable scheduled PG mode hours</label></div>
                  <div class="row">
                    <div><label>PG Start Time</label><input type="time" id="pgStart" /></div>
                    <div><label>PG End Time</label><input type="time" id="pgEnd" /></div>
                  </div>
                  <label>Mode Override</label>
                  <select id="manualModeOverride">
                    <option value="AUTO">Auto (follow schedule)</option>
                    <option value="FAMILY">Force Family (PG) Mode</option>
                    <option value="EVENING">Force Evening Mode</option>
                  </select>
                </div>

                <div class="card">
                  <h2>Psalm 23 Header</h2>
                  <div class="row">
                    <div>
                      <label>Translation</label>
                      <select id="psalmTranslation">
                        <option value="KJV">KJV (Offline)</option>
                        <option value="WEB">WEB (Offline)</option>
                        <option value="CUSTOM">Custom (ESV/NIV/NLT)</option>
                      </select>
                    </div>
                    <div>
                      <label>Rotation Interval (seconds)</label>
                      <input type="number" id="psalmIntervalSeconds" min="5" max="120" />
                    </div>
                  </div>
                  <div class="check"><input type="checkbox" id="psalmShowReference" /><label for="psalmShowReference" style="margin:0">Show verse reference (e.g. Psalm 23:1)</label></div>
                  <label>Custom Verses (one verse per line when Translation = Custom)</label>
                  <textarea id="psalmCustomVerses" placeholder="Paste verses 1-6, one per line..."></textarea>
                </div>

                <div class="card">
                  <h2>Weather (Open-Meteo, no API key)</h2>
                  <label>City Label</label>
                  <input type="text" id="weatherCityLabel" placeholder="e.g. Seattle" />
                  <div class="row">
                    <div><label>Latitude</label><input type="number" step="0.0001" id="weatherLatitude" /></div>
                    <div><label>Longitude</label><input type="number" step="0.0001" id="weatherLongitude" /></div>
                  </div>
                  <div class="check"><input type="checkbox" id="weatherUseFahrenheit" /><label for="weatherUseFahrenheit" style="margin:0">Use Fahrenheit (°F)</label></div>
                </div>

                <div class="card">
                  <h2>Household Hub</h2>
                  <label>Private iCal (.ics) Calendar URL</label>
                  <input type="url" id="icalUrl" placeholder="https://calendar.google.com/calendar/ical/.../basic.ics" />
                  <label>Daily Devotional / Verse Note</label>
                  <textarea id="dailyDevotionalText"></textarea>
                  <label>Family Notes &amp; Reminders</label>
                  <textarea id="householdNotes"></textarea>
                  <div class="check"><input type="checkbox" id="preferSmartTube" /><label for="preferSmartTube" style="margin:0">Prefer SmartTube over stock YouTube</label></div>
                </div>

                <button onclick="save()">Save to TV</button>
                <div id="status"></div>
              </div>

              <script>
                const pad = n => String(n).padStart(2, '0');
                async function load() {
                  const res = await fetch('/api/settings');
                  const s = await res.json();
                  document.getElementById('pgScheduleEnabled').checked = s.pgScheduleEnabled;
                  document.getElementById('pgStart').value = pad(s.pgStartHour) + ':' + pad(s.pgStartMinute);
                  document.getElementById('pgEnd').value = pad(s.pgEndHour) + ':' + pad(s.pgEndMinute);
                  document.getElementById('manualModeOverride').value = s.manualModeOverride;
                  document.getElementById('psalmTranslation').value = s.psalmTranslation;
                  document.getElementById('psalmIntervalSeconds').value = s.psalmIntervalSeconds;
                  document.getElementById('psalmShowReference').checked = s.psalmShowReference;
                  document.getElementById('psalmCustomVerses').value = s.psalmCustomVerses || '';
                  document.getElementById('weatherCityLabel').value = s.weatherCityLabel || '';
                  document.getElementById('weatherLatitude').value = s.weatherLatitude || 0;
                  document.getElementById('weatherLongitude').value = s.weatherLongitude || 0;
                  document.getElementById('weatherUseFahrenheit').checked = s.weatherUseFahrenheit;
                  document.getElementById('icalUrl').value = s.icalUrl || '';
                  document.getElementById('dailyDevotionalText').value = s.dailyDevotionalText || '';
                  document.getElementById('householdNotes').value = s.householdNotes || '';
                  document.getElementById('preferSmartTube').checked = s.preferSmartTube;
                  document.getElementById('visualTheme').value = s.visualTheme || 'AURORA';
                }
                async function save() {
                  const [sh, sm] = (document.getElementById('pgStart').value || '06:00').split(':').map(Number);
                  const [eh, em] = (document.getElementById('pgEnd').value || '21:00').split(':').map(Number);
                  const payload = {
                    pgScheduleEnabled: document.getElementById('pgScheduleEnabled').checked,
                    pgStartHour: sh, pgStartMinute: sm,
                    pgEndHour: eh, pgEndMinute: em,
                    manualModeOverride: document.getElementById('manualModeOverride').value,
                    psalmTranslation: document.getElementById('psalmTranslation').value,
                    psalmIntervalSeconds: Number(document.getElementById('psalmIntervalSeconds').value) || 15,
                    psalmShowReference: document.getElementById('psalmShowReference').checked,
                    psalmCustomVerses: document.getElementById('psalmCustomVerses').value,
                    weatherCityLabel: document.getElementById('weatherCityLabel').value,
                    weatherLatitude: Number(document.getElementById('weatherLatitude').value) || 0,
                    weatherLongitude: Number(document.getElementById('weatherLongitude').value) || 0,
                    weatherUseFahrenheit: document.getElementById('weatherUseFahrenheit').checked,
                    icalUrl: document.getElementById('icalUrl').value,
                    dailyDevotionalText: document.getElementById('dailyDevotionalText').value,
                    householdNotes: document.getElementById('householdNotes').value,
                    preferSmartTube: document.getElementById('preferSmartTube').checked,
                    visualTheme: document.getElementById('visualTheme').value || 'AURORA'
                  };
                  const res = await fetch('/api/settings', { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(payload) });
                  document.getElementById('status').textContent = res.ok ? 'Saved! Your TV homescreen updated immediately.' : 'Error saving settings.';
                }
                load();
              </script>
            </body>
            </html>
        """.trimIndent()
    }
}
