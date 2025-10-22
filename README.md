<h1>📚 Library Loan Management System</h1>
<p>
  A <b>Java Client–Server application</b> for managing book loans in a library.<br>
  Developed as part of a programming assignment to demonstrate <b>socket communication</b>,
  <b>multithreading</b>, and <b>file import handling</b> in Java.
</p>
<hr>

<h2>Features</h2>

<ul>
  <li>🖥️ <b>Client–Server communication</b> via Java Sockets</li>
  <li>🔁 <b>Multithreading</b> on the server to handle multiple clients concurrently</li>
  <li>🔒 <b>Synchronization</b> using <code>synchronized (loans)</code> blocks to prevent race conditions</li>
  <li>📂 <b>Loan import functionality</b> using <code>ImportLoansManager</code></li>
  <li>⚙️ <b>Exception handling</b> with:
    <ul>
      <li><code>try</code> blocks for risky operations</li>
      <li><code>try-catch</code> for error handling and recovery</li>
      <li><code>try-with-resources</code> for automatic resource management (e.g., sockets, streams)</li>
      <li><code>InvalidCommandException</code> as a custom checked exception</li>
    </ul>
  </li>
  <li>🧠 <b>Object-oriented design</b> demonstrating modular structure and clean code</li>
</ul>

<hr>

<h2>Technologies Used</h2>

<ul>
  <li>Java 17 (or compatible)</li>
  <li>Maven for dependency management</li>
  <li>Socket API for networking</li>
  <li>Multithreading (Runnable interface)</li>
  <li>Synchronization mechanisms (<code>synchronized</code> keyword)</li>
  <li>Exception handling patterns</li>
</ul>

<hr>

<h2>How It Works</h2>

<ol>
  <li><b>LibraryServer</b> starts a socket on a specified port (default: <code>5000</code>).</li>
  <li>Each client connection creates a new <b>ClientInputManager</b> thread.</li>
  <li><b>LibraryClient</b> connects to the server using host and port values.</li>
  <li>Clients can send commands such as adding or listing loans.</li>
  <li><b>ImportLoansManager</b> can import loan data from a file or URL.</li>
  <li>Shared access to the <b>loans</b> map is protected by <code>synchronized</code> blocks to ensure thread safety.</li>
</ol>

<hr>

<h2>How to Run (single or multiple clients)</h2>

<ol>
  <li>Open the project in your IDE (e.g., IntelliJ or NetBeans).</li>
  <li>Build both <b>Client</b> and <b>Server</b> modules with Maven.</li>
  <li>Run <code>LibraryServer.java</code> first to start the server.<br>
      It will begin listening for client connections on the default port <code>5000</code>.</li>
  <li>In a new terminal (or IDE instance), run <code>LibraryClient.java</code> to connect to the server.</li>
  <li>To test <b>multithreading</b>, open multiple terminals or run multiple <b>LibraryClient</b> instances simultaneously.<br>
      Each client will connect to the same server and will be handled in its own thread (<code>ClientInputManager</code>).</li>
  <li>Clients can send commands such as adding, listing, or importing loans concurrently without interfering with each other,
      thanks to synchronization using <code>synchronized (loans)</code>.</li>
</ol>

<hr>

<h2>Author</h2>

<p>
  <b>Developed by:</b> Stefany Junges<br>
  <b>Project:</b> Library Loan Management System<br>
  <b>Year:</b> 2025
</p>

<hr>

<p>✨ Made with Java, for learning and experimentation ✨</p>
