from fastapi import FastAPI, Request, HTTPException
from fastapi.responses import RedirectResponse, HTMLResponse
import firebase_admin
from firebase_admin import credentials, auth
import os
import json
import base64

def add_firebase_auth_routes(fastapi_app: FastAPI):
    # Firebase configuration
    FIREBASE_PROJECT_ID = os.getenv("FIREBASE_PROJECT_ID")
    FIREBASE_SERVICE_ACCOUNT_KEY = os.getenv("FIREBASE_SERVICE_ACCOUNT_KEY")
    FIREBASE_WEB_API_KEY = os.getenv("FIREBASE_WEB_API_KEY")
    
    # Validate required environment variables
    if not all([FIREBASE_PROJECT_ID, FIREBASE_SERVICE_ACCOUNT_KEY, FIREBASE_WEB_API_KEY]):
        print("WARNING: Missing required Firebase environment variables")
        print(f"FIREBASE_PROJECT_ID: {'✓' if FIREBASE_PROJECT_ID else '✗'}")
        print(f"FIREBASE_SERVICE_ACCOUNT_KEY: {'✓' if FIREBASE_SERVICE_ACCOUNT_KEY else '✗'}")
        print(f"FIREBASE_WEB_API_KEY: {'✓' if FIREBASE_WEB_API_KEY else '✗'}")

    # Initialize Firebase Admin SDK
    try:
        if not firebase_admin._apps:
            if FIREBASE_SERVICE_ACCOUNT_KEY:
                # Decode base64 service account key
                service_account_info = json.loads(base64.b64decode(FIREBASE_SERVICE_ACCOUNT_KEY))
                cred = credentials.Certificate(service_account_info)
                firebase_admin.initialize_app(cred)
                print("Firebase Admin SDK initialized successfully")
            else:
                print("ERROR: Firebase service account key not provided")
    except Exception as e:
        print(f"Error initializing Firebase Admin SDK: {str(e)}")

    @fastapi_app.get("/login")
    async def login(req: Request):
        try:
            # Check if Firebase is properly configured
            if not all([FIREBASE_PROJECT_ID, FIREBASE_WEB_API_KEY]):
                print("ERROR: Firebase is not properly configured")
                return RedirectResponse(url="/error?message=Authentication+provider+not+configured")
            
            # Return Firebase login page
            html_content = f"""
            <!DOCTYPE html>
            <html>
            <head>
                <title>Firebase Login</title>
                <script src="https://www.gstatic.com/firebasejs/10.7.1/firebase-app-compat.js"></script>
                <script src="https://www.gstatic.com/firebasejs/10.7.1/firebase-auth-compat.js"></script>
                <style>
                    body {{
                        font-family: Arial, sans-serif;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        height: 100vh;
                        margin: 0;
                        background-color: #f5f5f5;
                    }}
                    .login-container {{
                        background: white;
                        padding: 2rem;
                        border-radius: 8px;
                        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                        max-width: 400px;
                        width: 100%;
                    }}
                    .login-button {{
                        width: 100%;
                        padding: 12px;
                        margin: 8px 0;
                        border: none;
                        border-radius: 4px;
                        cursor: pointer;
                        font-size: 16px;
                    }}
                    .google-btn {{
                        background-color: #4285f4;
                        color: white;
                    }}
                    .email-btn {{
                        background-color: #34a853;
                        color: white;
                    }}
                    .error {{
                        color: red;
                        margin-top: 10px;
                        display: none;
                    }}
                    h1 {{
                        text-align: center;
                        color: #333;
                    }}
                </style>
            </head>
            <body>
                <div class="login-container">
                    <h1>Login to Travel Agent</h1>
                    <button class="login-button google-btn" onclick="signInWithGoogle()">
                        Sign in with Google
                    </button>
                    <button class="login-button email-btn" onclick="signInWithEmail()">
                        Sign in with Email
                    </button>
                    <div id="error" class="error"></div>
                </div>

                <script>
                // Firebase configuration
                const firebaseConfig = {{
                    apiKey: "{FIREBASE_WEB_API_KEY}",
                    authDomain: "{FIREBASE_PROJECT_ID}.firebaseapp.com",
                    projectId: "{FIREBASE_PROJECT_ID}",
                }};

                // Initialize Firebase
                firebase.initializeApp(firebaseConfig);

                function showError(message) {{
                    document.getElementById('error').textContent = message;
                    document.getElementById('error').style.display = 'block';
                }}

                function signInWithGoogle() {{
                    const provider = new firebase.auth.GoogleAuthProvider();
                    firebase.auth().signInWithPopup(provider)
                        .then((result) => {{
                            return result.user.getIdToken();
                        }})
                        .then((idToken) => {{
                            // Send token to backend
                            fetch('/callback', {{
                                method: 'POST',
                                headers: {{
                                    'Content-Type': 'application/json',
                                }},
                                body: JSON.stringify({{ idToken: idToken }})
                            }})
                            .then(response => {{
                                if (response.ok) {{
                                    window.location.href = '/chat';
                                }} else {{
                                    showError('Authentication failed');
                                }}
                            }});
                        }})
                        .catch((error) => {{
                            console.error('Error:', error);
                            showError('Google sign-in failed: ' + error.message);
                        }});
                }}

                function signInWithEmail() {{
                    const email = prompt('Enter your email:');
                    const password = prompt('Enter your password:');
                    
                    if (email && password) {{
                        firebase.auth().signInWithEmailAndPassword(email, password)
                            .then((result) => {{
                                return result.user.getIdToken();
                            }})
                            .then((idToken) => {{
                                // Send token to backend
                                fetch('/callback', {{
                                    method: 'POST',
                                    headers: {{
                                        'Content-Type': 'application/json',
                                    }},
                                    body: JSON.stringify({{ idToken: idToken }})
                                }})
                                .then(response => {{
                                    if (response.ok) {{
                                        window.location.href = '/chat';
                                    }} else {{
                                        showError('Authentication failed');
                                    }}
                                }});
                            }})
                            .catch((error) => {{
                                console.error('Error:', error);
                                showError('Email sign-in failed: ' + error.message);
                            }});
                    }}
                }}
                </script>
            </body>
            </html>
            """
            return HTMLResponse(content=html_content)
        except Exception as e:
            print(f"Error during login: {str(e)}")
            return RedirectResponse(url="/error?message=Authentication+error")

    @fastapi_app.post("/callback")
    async def callback(req: Request):
        try:
            print("=" * 80)
            print("FIREBASE CALLBACK RECEIVED - Verifying token")
            
            # Get the JSON payload
            body = await req.json()
            id_token = body.get("idToken")
            
            if not id_token:
                print("No ID token received")
                raise HTTPException(status_code=400, detail="No ID token provided")
            
            # Verify the Firebase ID token
            decoded_token = auth.verify_id_token(id_token)
            user_id = decoded_token['uid']
            email = decoded_token.get('email', '')
            name = decoded_token.get('name', '')
            
            print(f"Token verification successful: user_id={user_id}, email={email}")
            
            # Store authentication information in session
            req.session["id_token"] = id_token
            req.session["user_id"] = user_id
            req.session["email"] = email
            req.session["username"] = name or email or user_id
            
            print(f"Authentication successful: username={req.session['username']}")
            print("=" * 80)
            return {"status": "success"}
        
        except Exception as e:
            print(f"Error during token verification: {str(e)}")
            import traceback
            traceback.print_exc()
            raise HTTPException(status_code=401, detail="Invalid token")

    @fastapi_app.get("/logout")
    async def logout(req: Request):
        # Clear all session data
        req.session.clear()
        print("User logged out, session cleared")
        return RedirectResponse(url="/login")

    @fastapi_app.get("/login-page")
    async def login_page():
        return RedirectResponse(url="/login")