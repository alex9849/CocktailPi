package net.alex9849.cocktailpi.endpoints;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import net.alex9849.cocktailpi.model.system.settings.DefaultFilterSettings;
import net.alex9849.cocktailpi.model.system.settings.I2CSettings;
import net.alex9849.cocktailpi.model.system.settings.Language;
import net.alex9849.cocktailpi.payload.dto.system.I2cAddressDto;
import net.alex9849.cocktailpi.payload.dto.system.settings.AppearanceSettingsDto;
import net.alex9849.cocktailpi.payload.dto.system.settings.DefaultFilterDto;
import net.alex9849.cocktailpi.payload.dto.system.settings.I2cSettingsDto;
import net.alex9849.cocktailpi.service.BackupService;
import net.alex9849.cocktailpi.service.EventModeService;
import net.alex9849.cocktailpi.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/system/")
public class SystemEndpoint {

    @Autowired
    private SystemService systemService;

    @Autowired
    private EventModeService eventModeService;

    @Autowired
    private BackupService backupService;

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "/pythonlibraries", method = RequestMethod.GET)
    public ResponseEntity<?> getPythonLibraries() throws IOException {
        return ResponseEntity.ok(systemService.getInstalledPythonLibraries());
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "/audiodevices", method = RequestMethod.GET)
    public ResponseEntity<?> getAudioDevices() throws IOException {
        return ResponseEntity.ok(systemService.getAudioDevices());
    }

    @RequestMapping(value = "settings/donated", method = RequestMethod.PUT)
    public ResponseEntity<?> setDonated(@RequestBody boolean value) {
        systemService.setDonated(value);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping(value = "settings/appearance", method = RequestMethod.PUT)
    public ResponseEntity<?> setAppearance(@RequestBody @Valid AppearanceSettingsDto.Duplex.Detailed settingsDto) {
        systemService.setAppearance(settingsDto);
        return ResponseEntity.ok(systemService.getAppearance());
    }

    @RequestMapping(value = "settings/appearance", method = RequestMethod.GET)
    public ResponseEntity<?> getAppearance() {
        return ResponseEntity.ok(systemService.getAppearance());
    }

    @RequestMapping(value = "settings/appearance/language", method = RequestMethod.GET)
    public ResponseEntity<?> getLanguages() {
        return ResponseEntity.ok(Language.values());
    }

    @RequestMapping(value = "settings/sawdonationdisclaimer", method = RequestMethod.PUT)
    public ResponseEntity<?> setDonated() {
        systemService.setOpenedDonationDisclaimer();
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping(value = "/shutdown", method = RequestMethod.PUT)
    public ResponseEntity<?> shutdown(@RequestParam(value = "isReboot", defaultValue = "false") boolean isReboot) throws IOException {
        systemService.shutdown(isReboot);
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "settings/global", method = RequestMethod.GET)
    public ResponseEntity<?> getGlobalSettings() {;
        return ResponseEntity.ok(systemService.getGlobalSettings());
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "settings/i2c", method = RequestMethod.PUT)
    public ResponseEntity<?> setI2C(@RequestBody @Valid I2cSettingsDto.Request dto) throws IOException {
        I2CSettings i2CSettings = systemService.fromDto(dto);
        systemService.setI2cSettings(i2CSettings);
        return ResponseEntity.ok(new I2cSettingsDto.Response(systemService.getI2cSettings()));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping(value = "settings/i2c", method = RequestMethod.GET)
    public ResponseEntity<?> getI2C() throws IOException {
        return ResponseEntity.ok(new I2cSettingsDto.Response(systemService.getI2cSettings()));
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "i2cprobe", method = RequestMethod.GET)
    public ResponseEntity<?> getI2CProbe() throws IOException {
        return ResponseEntity.ok(systemService.probeI2c().stream().map(I2cAddressDto.Response::new).toList());
    }

    @RequestMapping(value = "settings/defaultfilter", method = RequestMethod.GET)
    public ResponseEntity<?> getDefaultFilter() {
        return ResponseEntity.ok(new DefaultFilterDto.Duplex.Detailed(systemService.getDefaultFilterSettings()));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping(value = "settings/defaultfilter", method = RequestMethod.PUT)
    public ResponseEntity<?> getDefaultFilter(@Valid @RequestBody DefaultFilterDto.Duplex.Detailed filter) {
        DefaultFilterSettings dfs = systemService.fromDto(filter);
        dfs = systemService.setDefaultFilterSettings(dfs);
        return ResponseEntity.ok(new DefaultFilterDto.Duplex.Detailed(dfs));
    }

    /** Body: the id of the event collection, null turns the event mode off */
    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping(value = "settings/eventmode", method = RequestMethod.PUT)
    public ResponseEntity<?> setEventMode(@RequestBody(required = false) Long collectionId) {
        eventModeService.setCollection(collectionId);
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "version", method = RequestMethod.GET)
    public ResponseEntity<?> getVersion() {
        return ResponseEntity.ok(systemService.getVersion());
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "checkupdate", method = RequestMethod.GET)
    public ResponseEntity<?> checkUpdate() {
        return ResponseEntity.ok(systemService.checkUpdate());
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "performupdate", method = RequestMethod.POST)
    public ResponseEntity<?> performUpdate() {
        systemService.performUpdate();
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "backup", method = RequestMethod.GET)
    public void downloadBackup(HttpServletResponse response) throws IOException, SQLException {
        Path backup = backupService.createBackup();
        try {
            String fileName = "cocktailpi-backup-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm")) + ".db";
            response.setContentType("application/vnd.sqlite3");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            Files.copy(backup, response.getOutputStream());
        } finally {
            Files.delete(backup);
        }
    }

    // The raw request body, as a backup can exceed the multipart size limit
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "backup/restore", method = RequestMethod.POST)
    public ResponseEntity<?> uploadRestore(HttpServletRequest request) throws IOException {
        return ResponseEntity.ok(backupService.uploadRestore(request.getInputStream()));
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "backup/restore/confirm", method = RequestMethod.POST)
    public ResponseEntity<?> confirmRestore() throws IOException {
        backupService.confirmRestore();
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    @RequestMapping(value = "backup/restore", method = RequestMethod.GET)
    public ResponseEntity<?> getRestoreFailedAt() throws IOException {
        return ResponseEntity.ok(backupService.getRestoreFailedAt());
    }
}
