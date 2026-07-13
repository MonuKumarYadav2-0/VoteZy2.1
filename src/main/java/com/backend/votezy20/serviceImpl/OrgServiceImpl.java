package com.backend.votezy20.serviceImpl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.votezy20.entitiy.Organization;
import com.backend.votezy20.exception.DuplicateResourceException;
import com.backend.votezy20.exception.ResourceNotFoundException;
import com.backend.votezy20.repositories.OrgRepository;
import com.backend.votezy20.requestDTO.ChangePasswordRequest;
import com.backend.votezy20.requestDTO.OrgLoginRequest;
import com.backend.votezy20.requestDTO.OrgRegisterRequest;
import com.backend.votezy20.requestDTO.UpdateOrgProfileRequest;
import com.backend.votezy20.requestDTO.VerifyOtpRequest;
import com.backend.votezy20.responseDTO.AuthResponse;
import com.backend.votezy20.responseDTO.OrgProfileResponse;
import com.backend.votezy20.security.JwtService;
import com.backend.votezy20.service.EmailService;
import com.backend.votezy20.service.OrgService;
import com.backend.votezy20.service.OtpService;
import com.backend.votezy20.util.CodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OrgServiceImpl implements OrgService {
	private final OrgRepository orgRepo;
	private final OtpService otpService;
	private final EmailService emailService;
	private final RedisTemplate<String, Object> redisTemplate;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Override
	public String register(OrgRegisterRequest request) {

		if (orgRepo.existsByEmail(request.getEmail())) {

			throw new DuplicateResourceException("Organization already exists with this email.");
		}

		Organization organization = Organization.builder().orgName(request.getOrgName()).email(request.getEmail())
				.phone(request.getPhone()).address(request.getAddress()).password(request.getPassword()).build();

		String otp = otpService.createOtp(request.getEmail());

		redisTemplate.opsForValue().set("org:" + request.getEmail(), organization);

		emailService.sendOtpEmail(request.getEmail(), otp);

		System.out.println("====================="+otp+"================");
		return "OTP has been sent to your registered email.";
	}

	@Override
	public Boolean verifyRegistrationOtp(VerifyOtpRequest request) {

		otpService.verifyOtp(request.getEmail(), request.getOtp());

		String key = "org:" + request.getEmail();

		Organization organization = (Organization) redisTemplate.opsForValue().get(key);

		if (organization == null) {

			throw new RuntimeException("Registration session expired.");
		}

		organization.setPassword(passwordEncoder.encode(organization.getPassword()));

		organization.setOrgCode(CodeGenerator.generateOrgCode());

		organization.setIsVerified(true);

		orgRepo.save(organization);

		redisTemplate.delete(key);

		return true;
	}

	@Override
	public AuthResponse login(OrgLoginRequest request) {

		Organization organization = orgRepo.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found."));

		if (!organization.getIsVerified()) {

			throw new IllegalArgumentException("Organization is not verified.");
		}

		if (!passwordEncoder.matches(request.getPassword(), organization.getPassword())) {

			throw new IllegalArgumentException("Invalid email or password.");
		}

		Map<String, Object> claims = new HashMap<>();

		claims.put("role", "ADMIN");
		claims.put("orgCode", organization.getOrgCode());

		UserDetails userDetails = User.builder().username(organization.getEmail()).password(organization.getPassword())
				.roles("ADMIN").build();

		String token = jwtService.generateToken(claims, userDetails);

		return AuthResponse.builder().token(token).role("ADMIN").code(organization.getOrgCode())
				.name(organization.getOrgName()).build();
	}

	@Override
	@Transactional(readOnly = true)
	public OrgProfileResponse getProfile(String orgCode) {

		Organization organization = orgRepo.findByOrgCode(orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found."));

		return mapToProfileResponse(organization);
	}

	@Override
	public OrgProfileResponse updateProfile(String orgCode, UpdateOrgProfileRequest request) {

		Organization organization = getOrganizationByCode(orgCode);

		if (request.getOrgName() != null && !request.getOrgName().isBlank()) {
			organization.setOrgName(request.getOrgName());
		}

		if (request.getAddress() != null && !request.getAddress().isBlank()) {
			organization.setAddress(request.getAddress());
		}

		Organization updatedOrganization = orgRepo.save(organization);

		return mapToProfileResponse(updatedOrganization);
	}

	@Override
	public String resetOrganizationPassword(ChangePasswordRequest request) {

		Organization organization = orgRepo.findByOrgCode(request.getOrgCode())
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found."));

		if (!passwordEncoder.matches(request.getOldPassword(), organization.getPassword())) {

			throw new IllegalArgumentException("Old password is incorrect.");
		}

		if (passwordEncoder.matches(request.getNewPassword(), organization.getPassword())) {

			throw new IllegalArgumentException("New password cannot be same as old password.");
		}

		organization.setPassword(passwordEncoder.encode(request.getNewPassword()));

		orgRepo.save(organization);

		return "Password updated successfully.";
	}

	private Organization getOrganizationByCode(String orgCode) {

		return orgRepo.findByOrgCode(orgCode)
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found."));
	}

	private OrgProfileResponse mapToProfileResponse(Organization organization) {

		return OrgProfileResponse.builder().orgCode(organization.getOrgCode()).orgName(organization.getOrgName())
				.email(organization.getEmail()).address(organization.getAddress())
				.isVerified(organization.getIsVerified()).createdAt(organization.getCreatedAt()).build();
	}

}