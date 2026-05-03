package tr.com.vedatayaz.ecommerce.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.user.dto.*;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserAddress;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserProfile;
import tr.com.vedatayaz.ecommerce.user.repository.VedatUserAddressRepository;
import tr.com.vedatayaz.ecommerce.user.repository.VedatUserProfileRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VedatUserProfileServiceImpl {

    private final VedatUserProfileRepository profileRepository;
    private final VedatUserAddressRepository addressRepository;

    @Transactional(readOnly = true)
    public VedatProfileResponse profiliBul(Long userId) {
        var profile = profiliBulVeyaHata(userId);
        return profilResponseOlustur(profile);
    }

    @Transactional
    public VedatProfileResponse profilOlusturVeyaGetir(Long userId, String email) {
        return profileRepository.findByUserId(userId)
                .map(this::profilResponseOlustur)
                .orElseGet(() -> {
                    var yeniProfil = VedatUserProfile.builder()
                            .userId(userId)
                            .email(email)
                            .build();
                    var saved = profileRepository.save(yeniProfil);
                    log.info("Yeni kullanıcı profili oluşturuldu: userId={}", userId);
                    return profilResponseOlustur(saved);
                });
    }

    @Transactional
    public VedatProfileResponse profilGuncelle(Long userId, VedatUpdateProfileRequest request) {
        var profile = profiliBulVeyaHata(userId);
        if (request.firstName() != null) profile.setFirstName(request.firstName());
        if (request.lastName() != null)  profile.setLastName(request.lastName());
        if (request.phone() != null)     profile.setPhone(request.phone());
        if (request.avatarUrl() != null) profile.setAvatarUrl(request.avatarUrl());
        if (request.birthDate() != null) profile.setBirthDate(request.birthDate());
        if (request.gender() != null)    profile.setGender(request.gender());
        return profilResponseOlustur(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<VedatAddressResponse> adresleri(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream().map(this::adresResponseOlustur).toList();
    }

    @Transactional
    public VedatAddressResponse adresEkle(Long userId, VedatAddressRequest request) {
        if (request.isDefault()) {
            addressRepository.varsayilaniKaldir(userId);
        }
        var adres = VedatUserAddress.builder()
                .userId(userId)
                .title(request.title())
                .fullName(request.fullName())
                .phone(request.phone())
                .addressLine(request.addressLine())
                .city(request.city())
                .district(request.district())
                .zipCode(request.zipCode())
                .isDefault(request.isDefault())
                .build();
        return adresResponseOlustur(addressRepository.save(adres));
    }

    @Transactional
    public VedatAddressResponse adresGuncelle(Long userId, Long adresId, VedatAddressRequest request) {
        var adres = addressRepository.findByIdAndUserId(adresId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Adres bulunamadı"));

        if (request.isDefault()) {
            addressRepository.varsayilaniKaldir(userId);
        }

        adres.setTitle(request.title());
        adres.setFullName(request.fullName());
        adres.setPhone(request.phone());
        adres.setAddressLine(request.addressLine());
        adres.setCity(request.city());
        adres.setDistrict(request.district());
        adres.setZipCode(request.zipCode());
        adres.setDefault(request.isDefault());

        return adresResponseOlustur(addressRepository.save(adres));
    }

    @Transactional
    public void adresSil(Long userId, Long adresId) {
        var adres = addressRepository.findByIdAndUserId(adresId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Adres bulunamadı"));
        addressRepository.delete(adres);
    }

    @Transactional
    public VedatAddressResponse varsayilanAdresYap(Long userId, Long adresId) {
        addressRepository.varsayilaniKaldir(userId);
        var adres = addressRepository.findByIdAndUserId(adresId, userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Adres bulunamadı"));
        adres.setDefault(true);
        return adresResponseOlustur(addressRepository.save(adres));
    }

    private VedatUserProfile profiliBulVeyaHata(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.USER_NOT_FOUND, "Kullanıcı profili bulunamadı"));
    }

    private VedatProfileResponse profilResponseOlustur(VedatUserProfile profile) {
        var adresler = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(profile.getUserId())
                .stream().map(this::adresResponseOlustur).toList();
        return new VedatProfileResponse(
                profile.getUserId(), profile.getEmail(), profile.getFirstName(), profile.getLastName(),
                profile.getPhone(), profile.getAvatarUrl(), profile.getBirthDate(), profile.getGender(),
                adresler, profile.getCreatedAt());
    }

    private VedatAddressResponse adresResponseOlustur(VedatUserAddress adres) {
        return new VedatAddressResponse(adres.getId(), adres.getTitle(), adres.getFullName(),
                adres.getPhone(), adres.getAddressLine(), adres.getCity(), adres.getDistrict(),
                adres.getZipCode(), adres.getCountry(), adres.isDefault());
    }
}
