Authentication
GooLine uses Supabase for authentication. Phone OTP is implemented through a demo OTP provider because real SMS delivery requires an external SMS provider. In demo mode, the verification code is 123456.
The OTP functionality is isolated behind OtpRepository, allowing the demo implementation to be replaced with a real Supabase/SMS implementation without changing the presentation layer.

<img width="427" height="875" alt="image" src="https://github.com/user-attachments/assets/c1369625-553e-4888-89ec-72d1d9f8e660" />
<img width="429" height="887" alt="image" src="https://github.com/user-attachments/assets/63d64dc2-7c59-44a6-9813-45e09dea32c1" />

