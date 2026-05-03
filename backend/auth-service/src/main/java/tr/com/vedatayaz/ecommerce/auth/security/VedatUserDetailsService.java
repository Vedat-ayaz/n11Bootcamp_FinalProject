package tr.com.vedatayaz.ecommerce.auth.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VedatUserDetailsService implements UserDetailsService {

    private final VedatUserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        VedatUser kullanici = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Vedat: kullanici bulunamadi - " + email));

        var authorities = kullanici.getRoles().stream()
                .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                .toList();

        return new User(
                kullanici.getEmail(),
                kullanici.getPasswordHash(),
                kullanici.isActive(),
                true, true, true,
                authorities.isEmpty() ? List.of() : authorities
        );
    }
}
